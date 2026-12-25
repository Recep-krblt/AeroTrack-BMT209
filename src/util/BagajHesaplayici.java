package util;

import java.util.List;
import java.util.Locale;
import model.Bagaj;
import model.TakipEdilebilir;
import model.Ucus;

// Bagaj ucret hesabi, bant dagitimi ve ortalama hesaplari.
public final class BagajHesaplayici {

    public static final double STANDART_SINIR_KG = Bagaj.STANDART_SINIR_KG;
    public static final double OZEL_SINIR_KG = Bagaj.OZEL_SINIR_KG;
    public static final double KABIN_SINIR_KG = Bagaj.KABIN_SINIR_KG;
    public static final double KG_BASI_EK_UCRET = Bagaj.KG_BASI_EK_UCRET;
    public static final double SABIT_ISLEM_UCRETI = Bagaj.SABIT_ISLEM_UCRETI;

    // Konveyor bolge isimleri
    public static final String[] KONVEYOR_BOLGELERI = TakipEdilebilir.KONVEYOR_BOLGELERI;

    private static final double[] ONCELIK_CARPANLARI = new double[5];

    static {
        // Oncelik seviyesi 1..5 icin katsayi tablosu baslatilir
        for (int i = 0; i < ONCELIK_CARPANLARI.length; i++) {
            ONCELIK_CARPANLARI[i] = 1.0 + (i * 0.10);
        }
    }

    // Yardimci siniftan nesne uretilmesin diye private yapici.
    private BagajHesaplayici() {
    }

    // Sira numarasina gore bagajin gidecegi bolgeyi secer.
    public static String bantBolgesiSec(int siraNo) {
        int uzunluk = KONVEYOR_BOLGELERI.length;
        // Negatif sira numaralarinda indeks eksi cikmasin diye
        int indeks = ((siraNo % uzunluk) + uzunluk) % uzunluk;
        return KONVEYOR_BOLGELERI[indeks];
    }

    // Oncelik seviyesine (1-5) gore katsayi dondurur.
    public static double oncelikCarpaniGetir(byte oncelikSeviyesi) {
        int indeks = oncelikSeviyesi - 1;
        if (indeks < 0 || indeks >= ONCELIK_CARPANLARI.length) {
            return 1.0;
        }
        return ONCELIK_CARPANLARI[indeks];
    }

    // Siniri asan agirlik icin ek ucret hesaplar.
    public static double ucretHesapla(double agirlikKg, double sinirKg) {
        if (agirlikKg <= sinirKg) {
            return 0.0;
        }
        double asimKg = agirlikKg - sinirKg;
        return asimKg * KG_BASI_EK_UCRET;
    }

    // Ek ucreti verilen carpanla hesaplar.
    public static double ucretHesapla(double agirlikKg, double sinirKg, double carpan) {
        double hamEkstra = ucretHesapla(agirlikKg, sinirKg);
        return hamEkstra * carpan;
    }

    // Ucus tipinin katsayisini uygulayarak tahmini tutar dondurur.
    public static double ucretHesapla(Bagaj bagaj, Ucus ucus) {
        if (bagaj == null) {
            return 0.0;
        }
        double baz = bagaj.toplamUcretGetir();
        double ucusCarpani = (ucus != null) ? ucus.bagajKatsayisiGetir() : 1.0;
        return baz * ucusCarpani;
    }

    // Metni tam sayiya cevirir; hatada varsayilan degeri doner.
    public static int guvenliIntCevir(String metin, int varsayilanDeger) {
        try {
            Integer sarmalanmis = Integer.valueOf(metin.trim());
            return sarmalanmis;
        } catch (Exception e) {
            return varsayilanDeger;
        }
    }

    // "evet", "e" veya "true" degerlerini true olarak dondurur.
    public static boolean evetMiCoz(String etiket) {
        if (etiket == null) {
            return false;
        }
        String temiz = etiket.trim().toLowerCase(Locale.ROOT);
        Boolean sonuc = Boolean.valueOf(temiz.equals("true") || temiz.equals("evet") || temiz.equals("e"));
        return sonuc;
    }

    // Sayisal listenin ortalamasini dondurur.
    public static double ortalamaDegerHesapla(List<? extends Number> sayilar) {
        if (sayilar == null || sayilar.isEmpty()) {
            return 0.0;
        }
        double toplam = 0.0;
        int adet = 0;
        for (Number n : sayilar) {
            if (n != null) {
                toplam = toplam + n.doubleValue();
                adet++;
            }
        }
        if (adet == 0) {
            return 0.0;
        }
        return toplam / adet;
    }

    // Listedeki kayitlari numaralandirarak konsola yazar.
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
