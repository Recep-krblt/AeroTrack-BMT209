package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

// Tum bagaj turleri icin ortak alanlari ve temel metotlari tutan ust sinif.
public abstract class Bagaj implements TakipEdilebilir, Ucretlendirilebilir, Comparable<Bagaj> {

    public static final double MAKS_BAGAJ_AGIRLIGI_KG = 50.0;
    public static final double STANDART_SINIR_KG = 20.0;
    public static final double OZEL_SINIR_KG = 25.0;
    public static final double KABIN_SINIR_KG = 8.0;
    public static final double KG_BASI_EK_UCRET = 120.0;
    public static final double SABIT_ISLEM_UCRETI = 50.0;
    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    public static final String TABLO_BASLIGI =
            "Takip No | Bagaj Turu  | Yolcu Adi          | Ucus  | Agirlik (Sinir)    | Oncelik | ToplamUcret | TransferDurum | Ek Detay";

    private static int toplamBagajSayaci = 1000;

    // Takip numarasi sadece ilk kayitta atanir.
    private final String takipNo;
    private String yolcuAdi;
    private String ucusKodu;
    private double agirlikKg;
    private byte oncelikSeviyesi;
    private String konum;
    private String durum;
    private LocalDateTime kayitZamani;
    private final long kayitEpochMs;
    private boolean yuklendiMi;

    // Yeni takip numarasi ureterek bagaj olusturur.
    protected Bagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi)
            throws GecersizBagajVerisiException {
        this(yeniTakipNoUret(), yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi,
                KONVEYOR_BOLGELERI[0], DURUM_KAYIT_ALINDI, LocalDateTime.now());
    }

    // Dosyadan yukleme veya alt siniflar icin tum alanlarla bagaj olusturur.
    protected Bagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                    byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani)
            throws GecersizBagajVerisiException {
        metinGuvenligiDogrula(takipNo, "Takip numarasi");
        // Windows Turkce ayarinda i/I harfleri kaymasin diye ROOT locale
        this.takipNo = takipNo.trim().toUpperCase(Locale.ROOT);
        setYolcuAdi(yolcuAdi);
        setUcusKodu(ucusKodu);
        setAgirlikKg(agirlikKg);
        setOncelikSeviyesi(oncelikSeviyesi);
        setKonum(konum);
        setDurum(durum);
        this.kayitZamani = (kayitZamani != null) ? kayitZamani : LocalDateTime.now();
        this.kayitEpochMs = System.currentTimeMillis();
        yuklenmeDurumunuGuncelle();
        sayacSenkronizeEt(this.takipNo);
    }

    // Siradaki BG-XXXX takip numarasini uretir.
    public static synchronized String yeniTakipNoUret() {
        toplamBagajSayaci++;
        return "BG-" + toplamBagajSayaci;
    }

    // Son uretilen takip sayacini dondurur.
    public static synchronized int getToplamBagajSayaci() {
        return toplamBagajSayaci;
    }

    // Dosyadan gelen takip numarasina gore otomatik sayaci ileri ceker.
    private static synchronized void sayacSenkronizeEt(String mevcutTakipNo) {
        if (mevcutTakipNo.startsWith("BG-") && mevcutTakipNo.length() > 3) {
            try {
                int numara = Integer.parseInt(mevcutTakipNo.substring(3).trim());
                if (numara > toplamBagajSayaci) {
                    toplamBagajSayaci = numara;
                }
            } catch (NumberFormatException ignored) {
                // Ozel takip kodlarinda sayac guncellenmez
            }
        }
    }

    // Metin alanlarinin bos veya '|' icerip icermedigini kontrol eder.
    protected static void metinGuvenligiDogrula(String deger, String alanAdi)
            throws GecersizBagajVerisiException {
        if (deger == null || deger.trim().isEmpty()) {
            throw new GecersizBagajVerisiException(alanAdi + " bos birakilamaz.");
        }
        if (deger.contains("|") || deger.contains("\n") || deger.contains("\r")) {
            throw new GecersizBagajVerisiException(alanAdi + " '|' veya satir sonu karakteri iceremez.");
        }
    }

    // Siniri asan agirlik icin carpanli ekstra ucreti hesaplar.
    protected static double ekstraAgirlikHesapla(double agirlikKg, double sinirKg, double carpan) {
        if (agirlikKg <= sinirKg) {
            return 0.0;
        }
        return (agirlikKg - sinirKg) * KG_BASI_EK_UCRET * carpan;
    }

    // Bagaj tur adini dondurur.
    public abstract String bagajTurunuGetir();

    // Ture gore ucretsiz agirlik sinirini (kg) dondurur.
    public abstract double ucretsizSinirKgGetir();

    // Alt siniflara gore ekstra agirlik ve ek hizmet ucretini hesaplar.
    @Override
    public abstract double ekstraAgirlikUcretiHesapla();

    // Oncelik carpanina gore sabit temel islem ucretini dondurur.
    @Override
    public double temelUcretHesapla() {
        double carpan = 1.0 + ((this.oncelikSeviyesi - 1) * 0.10);
        return SABIT_ISLEM_UCRETI * carpan;
    }

    // Temel ucret ile ekstra ucret toplamini dondurur.
    @Override
    public double toplamUcretGetir() {
        return temelUcretHesapla() + ekstraAgirlikUcretiHesapla();
    }

    // Ucretsiz sinir asilmissa true doner.
    public boolean agirlikSiniriniAstiMi() {
        return this.agirlikKg > ucretsizSinirKgGetir();
    }

    // Alt siniflarda konum metnini ucus kodu ile birlestirir.
    protected String konumFormatla(String bolge) {
        String temiz = (bolge == null || bolge.trim().isEmpty()) ? "Bilinmeyen Bolge" : bolge.trim();
        return "[" + this.ucusKodu + "] " + temiz;
    }

    // TakipEdilebilir metotlari

    // Takip numarasi degistirilmesin diye final.
    public final String getTakipNo() {
        return this.takipNo;
    }

    // Interface icin bagajin takip kodunu dondurur.
    @Override
    public String getTakipKodu() {
        return this.takipNo;
    }

    // Bagajin ucus koduyla bicimlenmis anlik konumunu dondurur.
    @Override
    public synchronized String anlikKonumGetir() {
        return konumFormatla(this.konum);
    }

    // Gecerliyse konum ve durum bilgisini gunceller.
    @Override
    public synchronized void durumGuncelle(String yeniKonum, String yeniDurum) {
        if (yeniKonum != null && !yeniKonum.trim().isEmpty()
                && !yeniKonum.contains("|") && !yeniKonum.contains("\n") && !yeniKonum.contains("\r")) {
            this.konum = yeniKonum.trim();
        }
        if (yeniDurum != null && !yeniDurum.trim().isEmpty()
                && !yeniDurum.contains("|") && !yeniDurum.contains("\n") && !yeniDurum.contains("\r")) {
            this.durum = yeniDurum.trim().toUpperCase(Locale.ROOT);
        }
        yuklenmeDurumunuGuncelle();
    }

    // Durum metnine gore yuklendiMi bayragini esitler.
    private void yuklenmeDurumunuGuncelle() {
        this.yuklendiMi = DURUM_YUKLENDI.equals(this.durum) || DURUM_TESLIM_EDILDI.equals(this.durum);
    }

    // Bagajin tek satirlik takip ozetini uretir.
    @Override
    public synchronized String takipOzetiOlustur() {
        return String.format("%s | %s | Yolcu: %s | Durum: %s | Konum: %s | Kayit: %s",
                this.takipNo, bagajTurunuGetir(), this.yolcuAdi, this.durum,
                anlikKonumGetir(), this.kayitZamani.format(TARIH_FORMATI));
    }

    // Getter ve setter metotlari

    // Yolcu adini dondurur.
    public String getYolcuAdi() {
        return this.yolcuAdi;
    }

    // Yolcu adini dogrulayip kaydeder.
    public void setYolcuAdi(String yolcuAdi) throws GecersizBagajVerisiException {
        metinGuvenligiDogrula(yolcuAdi, "Yolcu adi");
        if (yolcuAdi.trim().length() < 2) {
            throw new GecersizBagajVerisiException("Yolcu adi 2 karakterden kisa olamaz.");
        }
        this.yolcuAdi = yolcuAdi.trim();
    }

    // Bagajin bagli oldugu ucus kodunu dondurur.
    public String getUcusKodu() {
        return this.ucusKodu;
    }

    // Ucus kodunu dogrulayip buyuk harfle kaydeder.
    public void setUcusKodu(String ucusKodu) throws GecersizBagajVerisiException {
        metinGuvenligiDogrula(ucusKodu, "Ucus kodu");
        if (ucusKodu.trim().length() < 3) {
            throw new GecersizBagajVerisiException("Ucus kodu gecersiz (en az 3 karakter olmali).");
        }
        this.ucusKodu = ucusKodu.trim().toUpperCase(Locale.ROOT);
    }

    // Bagaj agirligini (kg) dondurur.
    public double getAgirlikKg() {
        return this.agirlikKg;
    }

    // Agirligin sonlu ve izin verilen aralikta oldugunu kontrol edip atar.
    public void setAgirlikKg(double agirlikKg) throws GecersizBagajVerisiException {
        if (!Double.isFinite(agirlikKg) || agirlikKg <= 0.0 || agirlikKg > MAKS_BAGAJ_AGIRLIGI_KG) {
            throw new GecersizBagajVerisiException(
                    "Bagaj agirligi 0 ile " + MAKS_BAGAJ_AGIRLIGI_KG + " kg arasinda sonlu bir sayi olmalidir.");
        }
        this.agirlikKg = agirlikKg;
    }

    // Oncelik seviyesini (1-5) dondurur.
    public byte getOncelikSeviyesi() {
        return this.oncelikSeviyesi;
    }

    // Oncelik seviyesini 1-5 araliginda dogrulayip atar.
    public void setOncelikSeviyesi(byte oncelikSeviyesi) throws GecersizBagajVerisiException {
        if (oncelikSeviyesi < 1 || oncelikSeviyesi > 5) {
            throw new GecersizBagajVerisiException("Oncelik seviyesi 1 ile 5 arasinda olmalidir.");
        }
        this.oncelikSeviyesi = oncelikSeviyesi;
    }

    // Bagajin ham konum bilgisini dondurur.
    public synchronized String getKonum() {
        return this.konum;
    }

    // Konum bilgisini dogrulayip gunceller.
    public synchronized void setKonum(String konum) throws GecersizBagajVerisiException {
        metinGuvenligiDogrula(konum, "Konum bilgisi");
        this.konum = konum.trim();
    }

    // Bagajin transfer durumunu dondurur.
    public synchronized String getDurum() {
        return this.durum;
    }

    // Durum bilgisini buyuk harfle kaydedip yuklenme bayragini gunceller.
    public synchronized void setDurum(String durum) throws GecersizBagajVerisiException {
        metinGuvenligiDogrula(durum, "Durum bilgisi");
        this.durum = durum.trim().toUpperCase(Locale.ROOT);
        yuklenmeDurumunuGuncelle();
    }

    // Kayit tarih ve saatini dondurur.
    public LocalDateTime getKayitZamani() {
        return this.kayitZamani;
    }

    // Null degilse kayit zamanini gunceller.
    public void setKayitZamani(LocalDateTime kayitZamani) {
        if (kayitZamani != null) {
            this.kayitZamani = kayitZamani;
        }
    }

    // Kayit aninin milisaniye damgasini dondurur.
    public long getKayitEpochMs() {
        return this.kayitEpochMs;
    }

    // Bagajin ucaga yuklenip yuklenmedigini dondurur.
    public synchronized boolean isYuklendiMi() {
        return this.yuklendiMi;
    }

    // Yuklenme bilgisini gunceller ve durum alanini buna gore esitler.
    public synchronized void setYuklendiMi(boolean yuklendiMi) {
        this.yuklendiMi = yuklendiMi;
        if (yuklendiMi && !DURUM_YUKLENDI.equals(this.durum) && !DURUM_TESLIM_EDILDI.equals(this.durum)) {
            this.durum = DURUM_YUKLENDI;
        } else if (!yuklendiMi && (DURUM_YUKLENDI.equals(this.durum) || DURUM_TESLIM_EDILDI.equals(this.durum))) {
            this.durum = DURUM_KAYIT_ALINDI;
        }
    }

    // Dogal siralama: once ucus kodu, esitlikte takip numarasi.
    @Override
    public int compareTo(Bagaj diger) {
        if (diger == null) {
            throw new NullPointerException("Karsilastirilacak bagaj null olamaz.");
        }
        int ucusKarsilastirma = this.ucusKodu.compareTo(diger.ucusKodu);
        if (ucusKarsilastirma != 0) {
            return ucusKarsilastirma;
        }
        return this.takipNo.compareTo(diger.takipNo);
    }

    // Takip numarasina gore esitlik kontrolu yapar.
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

    // Takip numarasindan hash kodu uretir.
    @Override
    public int hashCode() {
        return Objects.hash(this.takipNo);
    }

    // Bagaj satir bilgisini tablo biciminde dondurur.
    @Override
    public synchronized String toString() {
        String sinirEtiketi = agirlikSiniriniAstiMi() ? "ASIM VAR" : "NORMAL";
        return String.format("%-8s | %-11s | %-18s | %-6s | %5.1f kg (%-8s) | %-7d | %8.2f TL | %-13s",
                this.takipNo, bagajTurunuGetir(), this.yolcuAdi, this.ucusKodu,
                this.agirlikKg, sinirEtiketi, this.oncelikSeviyesi, toplamUcretGetir(), this.durum);
    }
}
