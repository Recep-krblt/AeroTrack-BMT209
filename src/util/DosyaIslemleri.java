package util;

import exception.GecersizBagajVerisiException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import model.Bagaj;
import model.DisHatUcusu;
import model.IcHatUcusu;
import model.KabinBagaji;
import model.KirilabilirBagaj;
import model.OzelBagaj;
import model.StandartBagaj;
import model.Ucus;
import service.HavalimaniMerkezi;

/**
 * Goreli dosya yollari ve File.separator kullanarak TXT dosyalarindan okuma ve yazma islemlerini yonetir.
 */
public final class DosyaIslemleri {

    public static final String VERI_KLASORU = "data";
    public static final String UCUS_DOSYASI = VERI_KLASORU + File.separator + "ucuslar.txt";
    public static final String BAGAJ_DOSYASI = VERI_KLASORU + File.separator + "bagajlar.txt";
    public static final String RAPOR_DOSYASI = VERI_KLASORU + File.separator + "gun_sonu_raporu.txt";

    private DosyaIslemleri() {
    }

    /**
     * Program acilisinda ucus ve bagaj dosyalarini okur.
     *
     * @param merkez Singleton HavalimaniMerkezi
     * @throws IOException Dosya okuma hatasi olusursa cagiran tarafa iletilir
     */
    public static void tumVerileriYukle(HavalimaniMerkezi merkez) throws IOException {
        klasorHazirla();
        ucuslariOku(merkez);
        bagajlariOku(merkez);
    }

    /**
     * Scanner(File) ve hasNextLine() kullanarak ucus kayitlarini okur.
     *
     * @param merkez Singleton merkez
     * @throws IOException Okuma hatasinda
     */
    public static void ucuslariOku(HavalimaniMerkezi merkez) throws IOException {
        File dosya = new File(UCUS_DOSYASI);
        if (!dosya.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(dosya, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String satir = scanner.nextLine().trim();
                if (satir.isEmpty() || satir.startsWith("#")) {
                    continue;
                }
                String[] parcalar = satir.split("\\|");
                if (parcalar.length < 9) {
                    continue;
                }
                try {
                    String tip = parcalar[0].trim().toUpperCase(Locale.ROOT);
                    String kod = parcalar[1].trim();
                    String kalkis = parcalar[2].trim();
                    String varis = parcalar[3].trim();
                    LocalDateTime zaman = LocalDateTime.parse(parcalar[4].trim(), Ucus.TARIH_FORMATI);
                    short sure = Short.parseShort(parcalar[5].trim());
                    int kapasite = Integer.parseInt(parcalar[6].trim());
                    String termAlan = parcalar[7].trim();
                    if (termAlan.isEmpty()) {
                        continue;
                    }
                    char terminal = termAlan.charAt(0);
                    String ekstra = parcalar[8].trim();

                    Ucus ucus;
                    if ("DISHAT".equals(tip)) {
                        ucus = new DisHatUcusu(kod, kalkis, varis, zaman, sure, kapasite, terminal, ekstra);
                    } else if ("ICHAT".equals(tip)) {
                        ucus = new IcHatUcusu(kod, kalkis, varis, zaman, sure, kapasite, terminal,
                                Boolean.parseBoolean(ekstra));
                    } else {
                        continue;
                    }
                    merkez.ucusEkle(ucus);
                } catch (GecersizBagajVerisiException | RuntimeException e) {
                    System.err.println("Ucus satiri atlandi: " + satir + " (" + e.getMessage() + ")");
                }
            }
        }
    }

    /**
     * BufferedReader + FileReader ve try-with-resources kullanarak bagaj kayitlarini okur.
     *
     * @param merkez Singleton merkez
     * @throws IOException Dosya okuma hatasinda
     */
    public static void bagajlariOku(HavalimaniMerkezi merkez) throws IOException {
        File dosya = new File(BAGAJ_DOSYASI);
        if (!dosya.exists()) {
            return;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty() || satir.startsWith("#")) {
                    continue;
                }
                String[] p = satir.split("\\|");
                if (p.length < 10) {
                    continue;
                }
                try {
                    Bagaj bagaj = satirdanBagajOlustur(p);
                    if (bagaj != null) {
                        merkez.bagajKaydet(bagaj);
                    }
                } catch (GecersizBagajVerisiException | RuntimeException e) {
                    System.err.println("Bagaj satiri atlandi: " + satir + " (" + e.getMessage() + ")");
                }
            }
        }
    }

    private static Bagaj satirdanBagajOlustur(String[] p) throws GecersizBagajVerisiException {
        String tur = p[0].trim().toUpperCase(Locale.ROOT);
        String takipNo = p[1].trim();
        String yolcu = p[2].trim();
        String ucusKodu = p[3].trim();
        double agirlik = Double.parseDouble(p[4].trim());
        byte oncelik = Byte.parseByte(p[5].trim());
        String konum = p[6].trim();
        String durum = p[7].trim();
        LocalDateTime kayitZamani = LocalDateTime.parse(p[8].trim(), Bagaj.TARIH_FORMATI);

        switch (tur) {
            case "STANDART":
                int parca = Integer.parseInt(p[9].trim());
                boolean hizli = p.length > 10 && Boolean.parseBoolean(p[10].trim());
                return new StandartBagaj(takipNo, yolcu, ucusKodu, agirlik, oncelik,
                        konum, durum, kayitZamani, parca, hizli);
            case "OZEL":
                double sigorta = Double.parseDouble(p[9].trim());
                float desi = (p.length > 10) ? Float.parseFloat(p[10].trim()) : 25.0f;
                return new OzelBagaj(takipNo, yolcu, ucusKodu, agirlik, oncelik,
                        konum, durum, kayitZamani, sigorta, desi);
            case "KIRILABILIR":
                double kSigorta = Double.parseDouble(p[9].trim());
                float kDesi = (p.length > 10) ? Float.parseFloat(p[10].trim()) : 25.0f;
                boolean ambalaj = p.length <= 11 || Boolean.parseBoolean(p[11].trim());
                return new KirilabilirBagaj(takipNo, yolcu, ucusKodu, agirlik, oncelik,
                        konum, durum, kayitZamani, kSigorta, kDesi, ambalaj);
            case "KABIN":
                boolean olcu = Boolean.parseBoolean(p[9].trim());
                boolean dizustu = p.length > 10 && Boolean.parseBoolean(p[10].trim());
                return new KabinBagaji(takipNo, yolcu, ucusKodu, agirlik, oncelik,
                        konum, durum, kayitZamani, olcu, dizustu);
            default:
                return null;
        }
    }

    /**
     * Tum ucus ve bagaj verilerini dosyaya yazar.
     *
     * @param merkez Singleton merkez
     * @throws IOException Yazma hatasinda
     */
    public static void tumVerileriKaydet(HavalimaniMerkezi merkez) throws IOException {
        klasorHazirla();
        ucuslariYaz(merkez.getUcuslar());
        bagajlariYaz(merkez.getTumBagajlar());
    }

    private static void ucuslariYaz(List<Ucus> ucuslar) throws IOException {
        File hedef = new File(UCUS_DOSYASI);
        File gecici = new File(UCUS_DOSYASI + ".tmp");
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(gecici, StandardCharsets.UTF_8))) {
            yazici.write("# AeroTrack Ucus Kayitlari (TIP|KOD|KALKIS|VARIS|KALKIS_ZAMANI|SURE_DK|KAPASITE|TERMINAL|EKSTRA)");
            yazici.newLine();
            for (Ucus u : ucuslar) {
                if (u == null) {
                    continue;
                }
                String tip;
                String ekstra;
                if (u instanceof DisHatUcusu) {
                    tip = "DISHAT";
                    ekstra = ((DisHatUcusu) u).getGumrukKodu();
                } else if (u instanceof IcHatUcusu) {
                    tip = "ICHAT";
                    ekstra = String.valueOf(((IcHatUcusu) u).isHizliCheckInVarMi());
                } else {
                    throw new IllegalArgumentException("Desteklenmeyen ucus turu: " + u.getClass().getName());
                }
                yazici.write(String.join("|",
                        tip, u.getUcusKodu(), u.getKalkisHavalimani(), u.getVarisHavalimani(),
                        u.getKalkisZamani().format(Ucus.TARIH_FORMATI),
                        String.valueOf(u.getUcusSuresiDk()), String.valueOf(u.getKapasite()),
                        String.valueOf(u.getTerminalKodu()), ekstra));
                yazici.newLine();
            }
        }
        Files.move(gecici.toPath(), hedef.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static void bagajlariYaz(List<Bagaj> bagajlar) throws IOException {
        File hedef = new File(BAGAJ_DOSYASI);
        File gecici = new File(BAGAJ_DOSYASI + ".tmp");
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(gecici, StandardCharsets.UTF_8))) {
            yazici.write("# AeroTrack Bagaj Kayitlari (TUR|TAKIP_NO|YOLCU|UCUS|AGIRLIK|ONCELIK|KONUM|DURUM|KAYIT_ZAMANI|EK1|EK2|EK3)");
            yazici.newLine();
            for (Bagaj b : bagajlar) {
                yazici.write(bagajSatiraCevir(b));
                yazici.newLine();
            }
        }
        Files.move(gecici.toPath(), hedef.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static String bagajSatiraCevir(Bagaj b) {
        String temel = String.join("|",
                b.getTakipNo(), b.getYolcuAdi(), b.getUcusKodu(),
                String.valueOf(b.getAgirlikKg()), String.valueOf(b.getOncelikSeviyesi()),
                b.getKonum(), b.getDurum(), b.getKayitZamani().format(Bagaj.TARIH_FORMATI));

        if (b instanceof KirilabilirBagaj) {
            KirilabilirBagaj kb = (KirilabilirBagaj) b;
            return "KIRILABILIR|" + temel + "|" + kb.getEkSigortaBedeli() + "|"
                    + kb.getHacimDesi() + "|" + kb.isOzelAmbalajGerekliMi();
        }
        if (b instanceof OzelBagaj) {
            OzelBagaj ob = (OzelBagaj) b;
            return "OZEL|" + temel + "|" + ob.getEkSigortaBedeli() + "|" + ob.getHacimDesi();
        }
        if (b instanceof KabinBagaji) {
            KabinBagaji kab = (KabinBagaji) b;
            return "KABIN|" + temel + "|" + kab.isOlcuUygunMu() + "|" + kab.isDizustuVarMi();
        }
        if (b instanceof StandartBagaj) {
            StandartBagaj sb = (StandartBagaj) b;
            return "STANDART|" + temel + "|" + sb.getParcaSayisi() + "|" + sb.isHizliTeslimMi();
        }
        throw new IllegalArgumentException("Desteklenmeyen bagaj turu: " + b.getClass().getName());
    }

    /**
     * Varsayilan gun sonu rapor dosyasina ozet yazar (overload 1).
     */
    public static void raporKaydet(HavalimaniMerkezi merkez) throws IOException {
        raporKaydet(merkez, RAPOR_DOSYASI);
    }

    /**
     * Belirtilen dosya yoluna gun sonu raporunu yazar (overload 2).
     */
    public static void raporKaydet(HavalimaniMerkezi merkez, String dosyaYolu) throws IOException {
        klasorHazirla();
        File hedef = new File(dosyaYolu);
        File ustKlasor = hedef.getParentFile();
        if (ustKlasor != null && !ustKlasor.exists()) {
            ustKlasor.mkdirs();
        }
        File gecici = new File(dosyaYolu + ".tmp");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(gecici, StandardCharsets.UTF_8))) {
            bw.write("=== AEROTRACK GUN SONU TRANSFER RAPORU ===");
            bw.newLine();
            bw.write("Olusturulma: " + LocalDateTime.now().format(Bagaj.TARIH_FORMATI));
            bw.newLine();
            bw.write("Toplam Ucus: " + merkez.getUcuslar().size()
                    + " | Toplam Bagaj: " + merkez.getTumBagajlar().size());
            bw.newLine();
            bw.write(merkez.istatistikOlustur().toString());
            bw.newLine();
            bw.newLine();
            bw.write(merkez.ucusBazliDagilimOzeti());
            bw.newLine();
            bw.write("--- Tum Bagajlar ---");
            bw.newLine();
            bw.write(Bagaj.TABLO_BASLIGI);
            bw.newLine();
            for (Bagaj b : merkez.getTumBagajlar()) {
                bw.write(b.toString());
                bw.newLine();
            }
        }
        Files.move(gecici.toPath(), hedef.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static void klasorHazirla() {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
    }
}
