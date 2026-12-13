package util;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import model.Bagaj;

/**
 * Klavye girdisi dogrulama, duz metin konsol bicimlendirme ve generic listeleme yardimci sinifi.
 */
public final class KonsolYardimcisi {

    private static final String AYRAC = "--------------------------------------------------------------------------------";

    private KonsolYardimcisi() {
    }

    /**
     * Duz metin baslik yazdirir.
     */
    public static void baslikYazdir(String baslik) {
        System.out.println("\n" + AYRAC);
        System.out.println("  " + baslik.toUpperCase(Locale.ROOT));
        System.out.println(AYRAC);
    }

    public static void ayracCiz() {
        System.out.println(AYRAC);
    }

    /**
     * Sayi beklenen yere harf girildiginde programi sonlandirmadan tekrar giris ister.
     */
    public static int tamSayiOku(Scanner scanner, String mesaj, int min, int max) {
        while (true) {
            System.out.print(mesaj);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Girdi akisi sonlandi.");
            }
            String girdi = scanner.nextLine().trim();
            try {
                int deger = Integer.parseInt(girdi);
                if (deger < min || deger > max) {
                    System.out.println("Uyari: Lutfen " + min + " ile " + max + " arasinda bir tam sayi giriniz.");
                    continue;
                }
                return deger;
            } catch (NumberFormatException e) {
                System.out.println("Hatali giris! Sayi beklenirken gecersiz ifade girildi: '" + girdi + "'");
            }
        }
    }

    /**
     * Ondalikli sayi girdisini guvenli sekilde okur.
     */
    public static double ondalikOku(Scanner scanner, String mesaj, double min, double max) {
        while (true) {
            System.out.print(mesaj);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Girdi akisi sonlandi.");
            }
            String girdi = scanner.nextLine().trim().replace(',', '.');
            try {
                double deger = Double.parseDouble(girdi);
                if (!Double.isFinite(deger) || deger < min || deger > max) {
                    System.out.println("Uyari: Deger " + min + " ile " + max + " araliginda sonlu bir sayi olmalidir.");
                    continue;
                }
                return deger;
            } catch (NumberFormatException e) {
                System.out.println("Hatali giris! Lutfen gecerli bir ondalik sayi giriniz.");
            }
        }
    }

    /**
     * Bos olmayan metin girdisi okur.
     */
    public static String metinOku(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Girdi akisi sonlandi.");
            }
            String girdi = scanner.nextLine().trim();
            if (girdi.contains("|")) {
                System.out.println("Uyari: '|' karakteri kullanilamaz.");
                continue;
            }
            if (!girdi.isEmpty()) {
                return girdi;
            }
            System.out.println("Uyari: Bu alan bos birakilamaz.");
        }
    }

    /**
     * Evet/Hayir cevabini boolean olarak okur.
     */
    public static boolean evetHayirOku(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj + " (E/H): ");
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Girdi akisi sonlandi.");
            }
            String girdi = scanner.nextLine().trim().toUpperCase(Locale.ROOT);
            if (girdi.equals("E") || girdi.equals("EVET")) {
                return true;
            }
            if (girdi.equals("H") || girdi.equals("HAYIR")) {
                return false;
            }
            System.out.println("Uyari: Lutfen E (Evet) veya H (Hayir) giriniz.");
        }
    }

    /**
     * Generic metot 1: Sinirli tur parametresiyle (<T extends Bagaj>) bagaj listesini tablo halinde yazdirir.
     */
    public static <T extends Bagaj> void listeyiTabloYazdir(List<T> liste) {
        if (liste == null || liste.isEmpty()) {
            System.out.println("Gosterilecek bagaj kaydi bulunamadi.");
            return;
        }
        ayracCiz();
        System.out.println("No  | " + Bagaj.TABLO_BASLIGI);
        ayracCiz();
        for (int i = 0; i < liste.size(); i++) {
            System.out.printf("%-3d | %s%n", (i + 1), liste.get(i));
        }
        ayracCiz();
    }

    /**
     * Generic metot 2: Ic ice haritadaki toplam alt eleman sayisini hesaplar.
     */
    public static <K, V> int icIceHaritaElemanSayisi(Map<K, List<V>> harita) {
        if (harita == null) {
            return 0;
        }
        int toplam = 0;
        for (List<V> liste : harita.values()) {
            if (liste != null) {
                toplam += liste.size();
            }
        }
        return toplam;
    }
}
