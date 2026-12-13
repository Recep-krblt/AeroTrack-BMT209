package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import util.BagajHesaplayici;

/**
 * Tum bagaj turlerinin ortak ozelliklerini ve davranislarini tanimlayan soyut ust sinif.
 * TakipEdilebilir, Ucretlendirilebilir ve Comparable arayuzlerini uygular.
 */
public abstract class Bagaj implements TakipEdilebilir, Ucretlendirilebilir, Comparable<Bagaj> {

    public static final double MAKS_BAGAJ_AGIRLIGI_KG = 50.0;
    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    public static final String TABLO_BASLIGI =
            "Takip No | Bagaj Turu  | Yolcu Adi          | Ucus  | Agirlik (Sinir)    | Oncelik | ToplamUcret | TransferDurum | Ek Detay";

    private static int toplamBagajSayaci = 1000;

    // final alan: her bagaj yalnizca olusturuldugunda takip numarasi alir, degistirilemez
    private final String takipNo;
    private String yolcuAdi;
    private String ucusKodu;
    private double agirlikKg;
    private byte oncelikSeviyesi;
    private String konum;
    private String durum;
    private LocalDateTime kayitZamani;
    private long kayitEpochMs;
    private boolean yuklendiMi;

    /**
     * Otomatik takip numarasi ile yeni bagaj olusturur (yapici overloading 1).
     *
     * @param yolcuAdi        Yolcu adi soyadi
     * @param ucusKodu        Ucus kodu
     * @param agirlikKg       Bagaj agirligi (kg)
     * @param oncelikSeviyesi Oncelik seviyesi (1-5)
     * @throws GecersizBagajVerisiException Veriler null veya aralik disiysa
     */
    protected Bagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi)
            throws GecersizBagajVerisiException {
        this(yeniTakipNoUret(), yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi,
                BagajHesaplayici.KONVEYOR_BOLGELERI[0], DURUM_KAYIT_ALINDI, LocalDateTime.now());
    }

    /**
     * Tum alanlari belirterek bagaj olusturur (dosyadan yukleme ve alt sinif zinciri icin).
     *
     * @param takipNo         Takip numarasi
     * @param yolcuAdi        Yolcu adi soyadi
     * @param ucusKodu        Ucus kodu
     * @param agirlikKg       Bagaj agirligi (kg)
     * @param oncelikSeviyesi Oncelik seviyesi (1-5)
     * @param konum           Anlik konum
     * @param durum           Bagaj durumu
     * @param kayitZamani     Kayit tarih-saati
     * @throws GecersizBagajVerisiException Veriler null veya aralik disiysa
     */
    protected Bagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                    byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani)
            throws GecersizBagajVerisiException {
        if (takipNo == null || takipNo.trim().isEmpty()) {
            throw new GecersizBagajVerisiException("Takip numarasi bos olamaz.");
        }
        this.takipNo = takipNo.trim().toUpperCase();
        setYolcuAdi(yolcuAdi);
        setUcusKodu(ucusKodu);
        setAgirlikKg(agirlikKg);
        setOncelikSeviyesi(oncelikSeviyesi);
        setKonum(konum);
        setDurum(durum);
        this.kayitZamani = (kayitZamani != null) ? kayitZamani : LocalDateTime.now();
        this.kayitEpochMs = System.currentTimeMillis();
        this.yuklendiMi = DURUM_YUKLENDI.equals(this.durum) || DURUM_TESLIM_EDILDI.equals(this.durum);
        sayacSenkronizeEt(this.takipNo);
    }

    /**
     * Otomatik artan benzersiz takip numarasi uretir.
     *
     * @return BG-XXXX biciminde takip numarasi
     */
    public static synchronized String yeniTakipNoUret() {
        toplamBagajSayaci++;
        return "BG-" + toplamBagajSayaci;
    }

    /**
     * Toplam olusturulan/yuklenen bagaj sayaci degerini dondurur.
     *
     * @return Sayac degeri
     */
    public static int getToplamBagajSayaci() {
        return toplamBagajSayaci;
    }

    private static synchronized void sayacSenkronizeEt(String mevcutTakipNo) {
        if (mevcutTakipNo.startsWith("BG-") && mevcutTakipNo.length() > 3) {
            int numara = BagajHesaplayici.guvenliIntCevir(mevcutTakipNo.substring(3), 0);
            if (numara > toplamBagajSayaci) {
                toplamBagajSayaci = numara;
            }
        }
    }

    /**
     * Bagaj turunun adini dondurur (alt siniflarda ozellestirilir).
     *
     * @return Bagaj tur adi
     */
    public abstract String bagajTurunuGetir();

    /**
     * Bagaj turune gore ucretsiz agirlik sinirini (kg) dondurur.
     *
     * @return Ucretsiz sinir (kg)
     */
    public abstract double ucretsizSinirKgGetir();

    @Override
    public abstract double ekstraAgirlikUcretiHesapla();

    @Override
    public double temelUcretHesapla() {
        return BagajHesaplayici.SABIT_ISLEM_UCRETI * BagajHesaplayici.oncelikCarpaniGetir(this.oncelikSeviyesi);
    }

    @Override
    public double toplamUcretGetir() {
        return temelUcretHesapla() + ekstraAgirlikUcretiHesapla();
    }

    /**
     * Bagajin ucretsiz siniri asip asmadigini dondurur.
     *
     * @return Sinir asildiysa true
     */
    public boolean agirlikSiniriniAstiMi() {
        return this.agirlikKg > ucretsizSinirKgGetir();
    }

    /**
     * Yalnizca alt siniflar ve ayni paketteki siniflarin konum bilgisini bicimlendirmesi icin protected metot.
     *
     * @param bolge Ham bolge adi
     * @return Bicimlenmis konum metni
     */
    protected String konumFormatla(String bolge) {
        String temiz = (bolge == null || bolge.trim().isEmpty()) ? "Bilinmeyen Bolge" : bolge.trim();
        return "[" + this.ucusKodu + "] " + temiz;
    }

    // --- TakipEdilebilir metotlari ---

    /**
     * Alt siniflarin takip numarasinin degistirilmesini engellemek icin final tanimlanmistir.
     *
     * @return Bagaj takip numarasi
     */
    public final String getTakipNo() {
        return this.takipNo;
    }

    @Override
    public String getTakipKodu() {
        return this.takipNo;
    }

    @Override
    public String anlikKonumGetir() {
        return konumFormatla(this.konum);
    }

    @Override
    public synchronized void durumGuncelle(String yeniKonum, String yeniDurum) {
        if (yeniKonum != null && !yeniKonum.trim().isEmpty()) {
            this.konum = yeniKonum.trim();
        }
        if (yeniDurum != null && !yeniDurum.trim().isEmpty()) {
            this.durum = yeniDurum.trim().toUpperCase();
        }
        this.yuklendiMi = DURUM_YUKLENDI.equals(this.durum) || DURUM_TESLIM_EDILDI.equals(this.durum);
    }

    @Override
    public String takipOzetiOlustur() {
        return String.format("%s | %s | Yolcu: %s | Durum: %s | Konum: %s | Kayit: %s",
                this.takipNo, bagajTurunuGetir(), this.yolcuAdi, this.durum,
                anlikKonumGetir(), this.kayitZamani.format(TARIH_FORMATI));
    }

    // --- Getter ve Dogrulamali Setter Metotlari ---

    public String getYolcuAdi() {
        return this.yolcuAdi;
    }

    public void setYolcuAdi(String yolcuAdi) throws GecersizBagajVerisiException {
        if (yolcuAdi == null || yolcuAdi.trim().length() < 2) {
            throw new GecersizBagajVerisiException("Yolcu adi null veya 2 karakterden kisa olamaz.");
        }
        this.yolcuAdi = yolcuAdi.trim();
    }

    public String getUcusKodu() {
        return this.ucusKodu;
    }

    public void setUcusKodu(String ucusKodu) throws GecersizBagajVerisiException {
        if (ucusKodu == null || ucusKodu.trim().length() < 3) {
            throw new GecersizBagajVerisiException("Ucus kodu gecersiz (en az 3 karakter olmali).");
        }
        this.ucusKodu = ucusKodu.trim().toUpperCase();
    }

    public double getAgirlikKg() {
        return this.agirlikKg;
    }

    public void setAgirlikKg(double agirlikKg) throws GecersizBagajVerisiException {
        if (agirlikKg <= 0.0 || agirlikKg > MAKS_BAGAJ_AGIRLIGI_KG) {
            throw new GecersizBagajVerisiException(
                    "Bagaj agirligi 0 ile " + MAKS_BAGAJ_AGIRLIGI_KG + " kg arasinda olmalidir.");
        }
        this.agirlikKg = agirlikKg;
    }

    public byte getOncelikSeviyesi() {
        return this.oncelikSeviyesi;
    }

    public void setOncelikSeviyesi(byte oncelikSeviyesi) throws GecersizBagajVerisiException {
        if (oncelikSeviyesi < 1 || oncelikSeviyesi > 5) {
            throw new GecersizBagajVerisiException("Oncelik seviyesi 1 ile 5 arasinda olmalidir.");
        }
        this.oncelikSeviyesi = oncelikSeviyesi;
    }

    public String getKonum() {
        return this.konum;
    }

    public void setKonum(String konum) throws GecersizBagajVerisiException {
        if (konum == null || konum.trim().isEmpty()) {
            throw new GecersizBagajVerisiException("Konum bilgisi bos birakilamaz.");
        }
        this.konum = konum.trim();
    }

    public String getDurum() {
        return this.durum;
    }

    public void setDurum(String durum) throws GecersizBagajVerisiException {
        if (durum == null || durum.trim().isEmpty()) {
            throw new GecersizBagajVerisiException("Durum bilgisi bos birakilamaz.");
        }
        this.durum = durum.trim().toUpperCase();
    }

    public LocalDateTime getKayitZamani() {
        return this.kayitZamani;
    }

    public void setKayitZamani(LocalDateTime kayitZamani) {
        if (kayitZamani != null) {
            this.kayitZamani = kayitZamani;
        }
    }

    public long getKayitEpochMs() {
        return this.kayitEpochMs;
    }

    public boolean isYuklendiMi() {
        return this.yuklendiMi;
    }

    public void setYuklendiMi(boolean yuklendiMi) {
        this.yuklendiMi = yuklendiMi;
    }

    @Override
    public int compareTo(Bagaj diger) {
        if (diger == null) {
            return -1;
        }
        int ucusKarsilastirma = this.ucusKodu.compareTo(diger.ucusKodu);
        if (ucusKarsilastirma != 0) {
            return ucusKarsilastirma;
        }
        return this.takipNo.compareTo(diger.takipNo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Bagaj)) {
            return false;
        }
        Bagaj diger = (Bagaj) obj;
        return Objects.equals(this.takipNo, diger.takipNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.takipNo);
    }

    @Override
    public String toString() {
        String sinirEtiketi = agirlikSiniriniAstiMi() ? "ASIM VAR" : "NORMAL";
        return String.format("%-8s | %-11s | %-18s | %-6s | %5.1f kg (%-8s) | %-7d | %8.2f TL | %-13s",
                this.takipNo, bagajTurunuGetir(), this.yolcuAdi, this.ucusKodu,
                this.agirlikKg, sinirEtiketi, this.oncelikSeviyesi, toplamUcretGetir(), this.durum);
    }
}
