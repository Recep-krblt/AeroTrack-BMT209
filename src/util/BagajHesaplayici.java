package util;

import java.util.List;
import model.Bagaj;
import model.Ucus;

/**
 * Bagaj ucretlendirme, bant dagitimi ve istatistik hesaplamalari icin final yardimci sinif.
 * Alt siniflarla hesaplama kurallarinin degistirilmesini onlemek amaciyla final tanimlanmistir.
 */
public final class BagajHesaplayici {

    public static final double STANDART_SINIR_KG = 20.0;
    public static final double OZEL_SINIR_KG = 25.0;
    public static final double KABIN_SINIR_KG = 8.0;
    public static final double KG_BASI_EK_UCRET = 120.0;
    public static final double SABIT_ISLEM_UCRETI = 50.0;

    /** Tek boyutlu konveyor bolge dizisi */
    public static final String[] KONVEYOR_BOLGELERI = {
        "Check-In", "X-Ray Guvenlik", "Ayirma Bandi", "Ucak Yukleme", "Varis Teslim"
    };

    private static final double[] ONCELIK_CARPANLARI = new double[5];

    static {
        // Oncelik seviyesi 1..5 icin katsayi tablosu baslatilir
        for (int i = 0; i < ONCELIK_CARPANLARI.length; i++) {
            ONCELIK_CARPANLARI[i] = 1.0 + (i * 0.10);
        }
    }

    private BagajHesaplayici() {
        // Utility sinifindan nesne uretilmesini engeller
    }

    /**
     * Verilen sira numarasina gore bagajin yonlendirilecegi konveyor bolgesini mod (%) ile belirler.
     *
     * @param siraNo Bagaj sira numarasi
     * @return Konveyor bolge adi
     */
    public static String bantBolgesiSec(int siraNo) {
        int pozitifSira = siraNo < 0 ? -siraNo : siraNo;
        int indeks = pozitifSira % KONVEYOR_BOLGELERI.length;
        return KONVEYOR_BOLGELERI[indeks];
    }

    /**
     * Oncelik seviyesine gore tarife katsayisini dondurur.
     *
     * @param oncelikSeviyesi 1 ile 5 arasi oncelik
     * @return Carpan degeri
     */
    public static double oncelikCarpaniGetir(byte oncelikSeviyesi) {
        int indeks = oncelikSeviyesi - 1;
        if (indeks < 0 || indeks >= ONCELIK_CARPANLARI.length) {
            return 1.0;
        }
        return ONCELIK_CARPANLARI[indeks];
    }

    /**
     * Ucretsiz sinir asimini hesaplayarak ekstra agirlik ucretini dondurur (overload 1).
     *
     * @param agirlikKg Bagaj agirligi
     * @param sinirKg   Ucretsiz sinir
     * @return Ekstra ucret (TL)
     */
    public static double ucretHesapla(double agirlikKg, double sinirKg) {
        if (agirlikKg <= sinirKg) {
            return 0.0;
        }
        double asimKg = agirlikKg - sinirKg;
        return asimKg * KG_BASI_EK_UCRET;
    }

    /**
     * Carpan uygulayarak ekstra ucret hesaplar (overload 2).
     *
     * @param agirlikKg Bagaj agirligi
     * @param sinirKg   Ucretsiz sinir
     * @param carpan    Ozel/ucus carpani
     * @return Carpanli ekstra ucret (TL)
     */
    public static double ucretHesapla(double agirlikKg, double sinirKg, double carpan) {
        double hamEkstra = ucretHesapla(agirlikKg, sinirKg);
        return hamEkstra * carpan;
    }

    /**
     * Ucus tipinin bagaj katsayisini da hesaba katarak toplam tahmini ucreti dondurur (overload 3).
     *
     * @param bagaj Bagaj nesnesi
     * @param ucus  Ilgili ucus nesnesi
     * @return Ucus katsayili toplam ucret
     */
    public static double ucretHesapla(Bagaj bagaj, Ucus ucus) {
        if (bagaj == null) {
            return 0.0;
        }
        double baz = bagaj.toplamUcretGetir();
        double ucusCarpani = (ucus != null) ? ucus.bagajKatsayisiGetir() : 1.0;
        return baz * ucusCarpani;
    }

    /**
     * String veriden guvenli Wrapper donusumu yaparak tam sayi uretir.
     *
     * @param metin          Sayisal metin
     * @param varsayilanDeger Gecersizse donulecek deger
     * @return Tam sayi degeri
     */
    public static int guvenliIntCevir(String metin, int varsayilanDeger) {
        try {
            Integer sarmalanmis = Integer.valueOf(metin.trim());
            return sarmalanmis;
        } catch (Exception e) {
            return varsayilanDeger;
        }
    }

    /**
     * Oncelikli mi metnini Boolean wrapper ile cozer ve implicit/explicit donusum ornegi gosterir.
     *
     * @param etiket "EVET" veya "true" gibi metin
     * @return Boolean sonucu
     */
    public static boolean evetMiCoz(String etiket) {
        if (etiket == null) {
            return false;
        }
        String temiz = etiket.trim().toLowerCase();
        Boolean sonuc = Boolean.valueOf(temiz.equals("true") || temiz.equals("evet") || temiz.equals("e"));
        return sonuc;
    }

    /**
     * Ust sinirli wildcard (? extends Number) ile sayisal listelerin ortalamasini hesaplar.
     *
     * @param sayilar Sayisal deger listesi
     * @return Ortalama deger
     */
    public static double ortalamaDegerHesapla(List<? extends Number> sayilar) {
        if (sayilar == null || sayilar.isEmpty()) {
            return 0.0;
        }
        double toplam = 0.0;
        int adet = 0; // implicit int -> double donusumu bolmede kullanilir
        for (Number n : sayilar) {
            if (n != null) {
                toplam = toplam + n.doubleValue();
                adet++;
            }
        }
        if (adet == 0) {
            return 0.0;
        }
        double bolum = toplam / adet;
        int yuvarlanmisTam = (int) bolum; // explicit daraltma ornegi (kesir kontrolu icin)
        return (bolum - yuvarlanmisTam) == 0.0 ? (double) yuvarlanmisTam : bolum;
    }

    /**
     * Sinirsiz wildcard (?) kullanarak herhangi bir listenin eleman sayisi ve ilk ozetini yazdirir.
     *
     * @param kayitlar Herhangi bir turden liste
     */
    public static void listeOzetiYazdir(List<?> kayitlar) {
        if (kayitlar == null || kayitlar.isEmpty()) {
            System.out.println("Listede gosterilecek kayit bulunmuyor.");
            return;
        }
        System.out.println("Toplam kayit adedi: " + kayitlar.size());
        for (int i = 0; i < kayitlar.size(); i++) {
            Object o = kayitlar.get(i);
            System.out.println("  [" + (i + 1) + "] " + o);
        }
    }
}
