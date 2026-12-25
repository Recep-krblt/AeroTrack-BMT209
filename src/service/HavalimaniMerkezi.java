package service;

import exception.BagajBulunamadiException;
import exception.GecersizBagajVerisiException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import model.Bagaj;
import model.TakipEdilebilir;
import model.Ucus;

// Ucuslari, bagajlari ve transfer surecini yoneten tekil merkez sinifi.
public class HavalimaniMerkezi {

    private static HavalimaniMerkezi instance;

    private final List<Ucus> ucuslar;
    private final List<Bagaj> tumBagajlar;
    private final Map<String, Bagaj> takipHaritasi;
    private final Set<Bagaj> benzersizBagajSeti;
    private final Map<String, List<Bagaj>> ucusBagajHaritasi;
    private final TransferKuyrugu<Bagaj> transferKuyrugu;
    private final List<KonveyorDurumKaydi> dahiliLoglar;
    private final Object simulasyonKilidi;

    // Disaridan yeni ornek olusturulmasin diye private yapici.
    private HavalimaniMerkezi() {
        this.ucuslar = new ArrayList<>();
        this.tumBagajlar = new ArrayList<>();
        this.takipHaritasi = new HashMap<>();
        this.benzersizBagajSeti = new HashSet<>();
        this.ucusBagajHaritasi = new HashMap<>();
        this.transferKuyrugu = new TransferKuyrugu<>();
        this.dahiliLoglar = new ArrayList<>();
        this.simulasyonKilidi = new Object();
    }

    // Merkezin tek ornegini dondurur.
    public static synchronized HavalimaniMerkezi getInstance() {
        if (instance == null) {
            instance = new HavalimaniMerkezi();
        }
        return instance;
    }

    // Yuklenen bagaj sayisi ve toplam agirlik ozeti.
    public static class KonveyorIstatistik {
        private final int yuklenenAdet;
        private final double toplamAgirlikKg;

        // Yuklenen adet ve toplam agirlik degerlerini atar.
        public KonveyorIstatistik(int yuklenenAdet, double toplamAgirlikKg) {
            this.yuklenenAdet = yuklenenAdet;
            this.toplamAgirlikKg = toplamAgirlikKg;
        }

        // Yuklenen toplam bagaj sayisini dondurur.
        public int getYuklenenAdet() {
            return this.yuklenenAdet;
        }

        // Yuklenen bagajlarin toplam agirligini dondurur.
        public double getToplamAgirlikKg() {
            return this.toplamAgirlikKg;
        }

        // Istatistik ozetini tek satir olarak dondurur.
        @Override
        public String toString() {
            return String.format("Yuklenen: %d bagaj | Toplam Agirlik: %.2f kg",
                    this.yuklenenAdet, this.toplamAgirlikKg);
        }
    }

    // Yeni ucus ekler ve bos bagaj listesini hazirlar.
    public synchronized void ucusEkle(Ucus ucus) throws GecersizBagajVerisiException {
        if (ucus == null) {
            throw new GecersizBagajVerisiException("Ucus nesnesi null olamaz.");
        }
        for (Ucus mevcut : this.ucuslar) {
            if (mevcut.getUcusKodu().equalsIgnoreCase(ucus.getUcusKodu())) {
                throw new GecersizBagajVerisiException(ucus.getUcusKodu() + " kodlu ucus zaten kayitli.");
            }
        }
        this.ucuslar.add(ucus);
        this.ucusBagajHaritasi.computeIfAbsent(ucus.getUcusKodu(), k -> new ArrayList<>());
    }

    // Ucus koduna gore ucusu bulur.
    public synchronized Ucus ucusBul(String ucusKodu) {
        if (ucusKodu != null) {
            for (Ucus u : this.ucuslar) {
                if (u.getUcusKodu().equalsIgnoreCase(ucusKodu.trim())) {
                    return u;
                }
            }
        }
        throw new BagajBulunamadiException("Ucus bulunamadi: " + ucusKodu);
    }

    // Bagaji listelere ve yuklenmediyse transfer kuyruguna ekler.
    public synchronized void bagajKaydet(Bagaj bagaj) throws GecersizBagajVerisiException {
        if (bagaj == null) {
            throw new GecersizBagajVerisiException("Bagaj nesnesi null olamaz.");
        }
        if (!this.benzersizBagajSeti.add(bagaj)) {
            throw new GecersizBagajVerisiException(bagaj.getTakipNo() + " takip numarasi zaten mevcut.");
        }
        this.tumBagajlar.add(bagaj);
        this.takipHaritasi.put(bagaj.getTakipNo(), bagaj);

        List<Bagaj> ucusListesi = this.ucusBagajHaritasi.get(bagaj.getUcusKodu());
        if (ucusListesi == null) {
            ucusListesi = new ArrayList<>();
            this.ucusBagajHaritasi.put(bagaj.getUcusKodu(), ucusListesi);
        }
        ucusListesi.add(bagaj);

        if (!bagaj.isYuklendiMi()) {
            this.transferKuyrugu.ekle(bagaj);
        } else {
            for (Ucus u : this.ucuslar) {
                if (u.getUcusKodu().equalsIgnoreCase(bagaj.getUcusKodu())) {
                    u.kargoHucresiIsgalEt(bagaj.getKonum());
                    break;
                }
            }
        }
    }

    // Bagajin agirligini gunceller.
    public synchronized void bagajAgirligiGuncelle(String takipNo, double yeniAgirlik)
            throws GecersizBagajVerisiException {
        Bagaj hedef = bagajAra(takipNo);
        hedef.setAgirlikKg(yeniAgirlik);
        int indeks = this.tumBagajlar.indexOf(hedef);
        if (indeks >= 0) {
            this.tumBagajlar.set(indeks, hedef);
        }
        this.takipHaritasi.replace(hedef.getTakipNo(), hedef);
    }

    // Bagaji kayitlardan siler; ucaga yukluyse kargo hucresini bosaltir.
    public synchronized void bagajSil(String takipNo) {
        Bagaj hedef = bagajAra(takipNo);
        if (hedef.isYuklendiMi()) {
            for (Ucus u : this.ucuslar) {
                if (u.getUcusKodu().equalsIgnoreCase(hedef.getUcusKodu())) {
                    u.kargoHucresiBosalt(hedef.getKonum());
                    break;
                }
            }
        }
        this.tumBagajlar.remove(hedef);
        this.takipHaritasi.remove(hedef.getTakipNo());
        this.benzersizBagajSeti.remove(hedef);
        this.transferKuyrugu.sil(hedef);
        List<Bagaj> ucusListesi = this.ucusBagajHaritasi.get(hedef.getUcusKodu());
        if (ucusListesi != null) {
            ucusListesi.remove(hedef);
        }
    }

    // Takip numarasi ile tek bagaj arar.
    public synchronized Bagaj bagajAra(String takipNo) {
        if (takipNo == null || takipNo.trim().isEmpty()) {
            throw new BagajBulunamadiException("Takip numarasi bos olamaz.");
        }
        String anahtar = takipNo.trim().toUpperCase(Locale.ROOT);
        Bagaj bulunan = this.takipHaritasi.get(anahtar);
        if (bulunan == null) {
            throw new BagajBulunamadiException(anahtar + " takip numarali bagaj bulunamadi.");
        }
        return bulunan;
    }

    // Yolcu adi ve ucus koduna gore filtreleyip listeler.
    public synchronized List<Bagaj> bagajAra(String yolcuAdi, String ucusKodu) {
        List<Bagaj> eslesenler = new ArrayList<>();
        String arananAd = (yolcuAdi == null) ? "" : yolcuAdi.trim().toLowerCase(Locale.ROOT);
        String arananUcus = (ucusKodu == null) ? "" : ucusKodu.trim().toUpperCase(Locale.ROOT);

        for (Bagaj b : this.tumBagajlar) {
            boolean adUyuyor = arananAd.isEmpty()
                    || b.getYolcuAdi().toLowerCase(Locale.ROOT).contains(arananAd);
            boolean ucusUyuyor = arananUcus.isEmpty() || b.getUcusKodu().equalsIgnoreCase(arananUcus);
            if (adUyuyor && ucusUyuyor) {
                eslesenler.add(b);
            }
        }
        return eslesenler;
    }

    // Verilen karsilastiriciya gore (null ise dogal sirayla) bagaj listesini dondurur.
    public synchronized List<Bagaj> siraliBagajlariGetir(Comparator<Bagaj> comparator) {
        if (comparator == null) {
            return new ArrayList<>(new TreeSet<>(this.tumBagajlar));
        }
        List<Bagaj> kopya = new ArrayList<>(this.tumBagajlar);
        kopya.sort(comparator);
        return kopya;
    }

    // Konveyor hareket logu ekler.
    synchronized void dahiliYuklemeLogla(KonveyorDurumKaydi kayit) {
        if (kayit != null) {
            this.dahiliLoglar.add(kayit);
        }
    }

    // X-Ray taramasindan gecen bagajin durumunu gunceller.
    public synchronized void bagajTaramaTamamla(Bagaj bagaj, String tarayiciAdi) {
        if (!bagaj.isYuklendiMi()) {
            String yeniBolge = TakipEdilebilir.KONVEYOR_BOLGELERI[1];
            bagaj.durumGuncelle(yeniBolge, TakipEdilebilir.DURUM_TARAMADA);
            dahiliYuklemeLogla(new KonveyorDurumKaydi(bagaj.getTakipNo(), tarayiciAdi, yeniBolge));
        }
    }

    // Bagaj icin ucakta bos kargo hucresi ayirip yukler.
    public synchronized boolean bagajiUcagaYukle(Bagaj bagaj, String bantAdi) {
        if (bagaj == null || bagaj.isYuklendiMi()) {
            return false;
        }
        Ucus hedefUcus = null;
        for (Ucus u : this.ucuslar) {
            if (u.getUcusKodu().equalsIgnoreCase(bagaj.getUcusKodu())) {
                hedefUcus = u;
                break;
            }
        }
        if (hedefUcus == null) {
            dahiliYuklemeLogla(new KonveyorDurumKaydi(bagaj.getTakipNo(), bantAdi, "UCUS_BULUNAMADI"));
            return false;
        }
        String hucre = hedefUcus.kargoHucresiAyir();
        if (hucre == null) {
            dahiliYuklemeLogla(new KonveyorDurumKaydi(bagaj.getTakipNo(), bantAdi, "KARGO_DOLU"));
            return false;
        }
        String konumEtiketi = TakipEdilebilir.KONVEYOR_BOLGELERI[3] + " (" + hucre + ")";
        bagaj.durumGuncelle(konumEtiketi, TakipEdilebilir.DURUM_YUKLENDI);
        dahiliYuklemeLogla(new KonveyorDurumKaydi(bagaj.getTakipNo(), bantAdi, konumEtiketi));
        return true;
    }

    // Once X-Ray taramasini, ardindan iki konveyor bandiyla ucak yuklemeyi calistirir.
    public int transferSimulasyonuBaslat() {
        // Ayni anda iki simulasyon calismasin diye ayri kilit kullaniyoruz
        synchronized (this.simulasyonKilidi) {
            List<Bagaj> yuklenmemisler = new ArrayList<>();
            synchronized (this) {
                this.transferKuyrugu.temizle();
                for (Bagaj b : this.tumBagajlar) {
                    if (!b.isYuklendiMi()) {
                        yuklenmemisler.add(b);
                        this.transferKuyrugu.ekle(b);
                    }
                }
            }

            if (yuklenmemisler.isEmpty()) {
                return 0;
            }

            GuvenlikTarayiciRunnable tarayiciGorevi = new GuvenlikTarayiciRunnable("XRay-Unite-1", yuklenmemisler, this);
            Thread tarayiciThread = new Thread(tarayiciGorevi, "Guvenlik-Tarayici");
            KonveyorYukleyiciThread bant1 = new KonveyorYukleyiciThread("Konveyor-Bant-1", this.transferKuyrugu, this);
            KonveyorYukleyiciThread bant2 = new KonveyorYukleyiciThread("Konveyor-Bant-2", this.transferKuyrugu, this);

            int toplamYuklenen = 0;
            try {
                tarayiciThread.start();
                tarayiciThread.join();

                bant1.start();
                bant2.start();
                bant1.join();
                bant2.join();

                toplamYuklenen = bant1.getYuklenenSayisi() + bant2.getYuklenenSayisi();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                tarayiciThread.interrupt();
                bant1.interrupt();
                bant2.interrupt();
                System.err.println("Transfer simulasyonu kesintiye ugradi: " + e.getMessage());
            } finally {
                System.out.println("Simulasyon tamamlandi. Taranan: " + tarayiciGorevi.getTarananSayisi()
                        + ", Yuklenen: " + toplamYuklenen);
            }
            return toplamYuklenen;
        }
    }

    // Ucus bazinda bagaj adet, agirlik ve toplam ucret ozetini hazirlar.
    public synchronized String ucusBazliDagilimOzeti() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- Ucus Bazli Bagaj Dagilimi (Map.entrySet) ---\n");
        sb.append("Ucus Kodu | Bagaj Adedi | Toplam Agirlik\n");
        for (Map.Entry<String, List<Bagaj>> girdi : this.ucusBagajHaritasi.entrySet()) {
            String ucusKodu = girdi.getKey();
            List<Bagaj> liste = girdi.getValue();
            double toplamKg = 0.0;
            for (Bagaj b : liste) {
                toplamKg += b.getAgirlikKg();
            }
            sb.append(String.format("%-9s | %5d bagaj | %8.1f kg%n",
                    ucusKodu, liste.size(), toplamKg));
        }
        sb.append("Takip Haritasi Anahtar Sayisi (keySet): ").append(this.takipHaritasi.keySet().size()).append("\n");
        double genelUcret = 0.0;
        for (Bagaj b : this.takipHaritasi.values()) {
            genelUcret += b.toplamUcretGetir();
        }
        sb.append(String.format("Tum Bagajlar Toplam Tahakkuk (values): %.2f TL%n", genelUcret));
        return sb.toString();
    }

    // Yuklenmis bagajlarin adet ve agirlik ozetini hesaplar.
    public synchronized KonveyorIstatistik istatistikOlustur() {
        int yuklenen = 0;
        double agirlik = 0.0;
        for (Bagaj b : this.tumBagajlar) {
            if (b.isYuklendiMi()) {
                yuklenen++;
                agirlik += b.getAgirlikKg();
            }
        }
        return new KonveyorIstatistik(yuklenen, agirlik);
    }

    // Kayitli ucus listesinin kopyasini dondurur.
    public synchronized List<Ucus> getUcuslar() {
        return new ArrayList<>(this.ucuslar);
    }

    // Tum bagaj listesinin kopyasini dondurur.
    public synchronized List<Bagaj> getTumBagajlar() {
        return new ArrayList<>(this.tumBagajlar);
    }

    // Ucus-bagaj haritasinin bagimsiz bir kopyasini dondurur.
    public synchronized Map<String, List<Bagaj>> getUcusBagajHaritasi() {
        Map<String, List<Bagaj>> kopya = new HashMap<>();
        for (Map.Entry<String, List<Bagaj>> girdi : this.ucusBagajHaritasi.entrySet()) {
            kopya.put(girdi.getKey(), new ArrayList<>(girdi.getValue()));
        }
        return kopya;
    }

    // Konveyor hareket loglarini metin listesi olarak dondurur.
    public synchronized List<String> getSonLoglar() {
        List<String> metinler = new ArrayList<>();
        for (KonveyorDurumKaydi kayit : this.dahiliLoglar) {
            metinler.add(kayit.toString());
        }
        return metinler;
    }

    // Bellekteki tum kayitlari ve kuyrugu temizler.
    public synchronized void verileriSifirla() {
        this.ucuslar.clear();
        this.tumBagajlar.clear();
        this.takipHaritasi.clear();
        this.benzersizBagajSeti.clear();
        this.ucusBagajHaritasi.clear();
        this.transferKuyrugu.temizle();
        this.dahiliLoglar.clear();
    }
}
