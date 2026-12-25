package app;

import exception.BagajBulunamadiException;
import exception.GecersizBagajVerisiException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import model.AgirlikComparator;
import model.Bagaj;
import model.DisHatUcusu;
import model.IcHatUcusu;
import model.KabinBagaji;
import model.KirilabilirBagaj;
import model.OzelBagaj;
import model.StandartBagaj;
import model.TakipEdilebilir;
import model.UcretVeTarihComparator;
import model.Ucretlendirilebilir;
import model.Ucus;
import service.HavalimaniMerkezi;
import util.BagajHesaplayici;
import util.DosyaIslemleri;
import util.KonsolYardimcisi;

// AeroTrack uygulamasinin ana sinifi ve konsol menusu.
public class AeroTrackApp {

    private static final HavalimaniMerkezi MERKEZ = HavalimaniMerkezi.getInstance();

    // Programin baslangic noktasi; verileri yukleyip menuyu acar.
    public static void main(String[] args) {
        verileriBaslangictaYukle();
        try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
            menuyuCalistir(scanner);
        }
    }

    // Acilista ucus ve bagaj dosyalarini okur.
    private static void verileriBaslangictaYukle() {
        try {
            DosyaIslemleri.tumVerileriYukle(MERKEZ);
            System.out.println("Baslangic verileri yuklendi -> Ucus: "
                    + MERKEZ.getUcuslar().size() + ", Bagaj: " + MERKEZ.getTumBagajlar().size());
        } catch (IOException e) {
            System.out.println("Baslangic dosyalari okunamadi, bos sistemle baslaniyor: " + e.getMessage());
        }
    }

    // Cikis secilene kadar ana menuyu dondurur.
    private static void menuyuCalistir(Scanner scanner) {
        int secim;
        do {
            KonsolYardimcisi.baslikYazdir("AeroTrack - Havalimani Bagaj ve Transfer Takip Sistemi");
            System.out.println("1. Yeni Ucus Tanimla (Ic Hat / Dis Hat)");
            System.out.println("2. Ucuslari ve 2D Kargo Bolmesi Haritasini Listele");
            System.out.println("3. Yeni Yolcu ve Bagaj Kaydi Olustur");
            System.out.println("4. Ekstra Bagaj Ucreti ve Bagaj Detayi Incele");
            System.out.println("5. Takip Numarasi ile Anlik Durum ve Konum Sorgula");
            System.out.println("6. Bagajlari Sirala ve Listele (Comparable / Comparator)");
            System.out.println("7. Es Zamanli Konveyor ve Ucak Yukleme Simulasyonunu Baslat");
            System.out.println("8. Istatistikler, Tarih Analizi ve Map Dagilim Raporu");
            System.out.println("9. Bagaj Agirligi Guncelle / Kayit Sil ve Dosyaya Kaydet");
            System.out.println("0. Gun Sonu Kaydini Al ve Cikis");

            try {
                secim = KonsolYardimcisi.tamSayiOku(scanner, "\nSeciminiz (0-9): ", 0, 9);
            } catch (IllegalStateException e) {
                System.out.println("\nGirdi akisi sonlandi, veriler kaydediliyor...");
                gunSonuKaydetVeCik();
                break;
            }

            switch (secim) {
                case 1:
                    yeniUcusTanimla(scanner);
                    break;
                case 2:
                    ucuslariListele(scanner);
                    break;
                case 3:
                    yeniBagajKaydi(scanner);
                    break;
                case 4:
                    polimorfikUcretIncele(scanner);
                    break;
                case 5:
                    takipNumarasiSorgula(scanner);
                    break;
                case 6:
                    bagajlariSiralaListele(scanner);
                    break;
                case 7:
                    simulasyonuCalistir();
                    break;
                case 8:
                    istatistikVeRaporGoster();
                    break;
                case 9:
                    bagajGuncelleVeyaSil(scanner);
                    break;
                case 0:
                    gunSonuKaydetVeCik();
                    break;
                default:
                    System.out.println("Gecersiz secim.");
                    break;
            }
        } while (secim != 0);
    }

    // Kullanicidan bilgileri alip ic veya dis hat ucusu ekler.
    private static void yeniUcusTanimla(Scanner scanner) {
        KonsolYardimcisi.baslikYazdir("Yeni Ucus Tanimlama");
        try {
            int tip = KonsolYardimcisi.tamSayiOku(scanner, "Ucus Turu (1: Ic Hat, 2: Dis Hat): ", 1, 2);
            String kod = KonsolYardimcisi.metinOku(scanner, "Ucus Kodu (or: TK305): ");
            String kalkis = KonsolYardimcisi.metinOku(scanner, "Kalkis Havalimani (or: IST): ");
            String varis = KonsolYardimcisi.metinOku(scanner, "Varis Havalimani (or: ADB): ");
            int saatSonra = KonsolYardimcisi.tamSayiOku(scanner, "Kalkisa kac saat var (1-720)?: ", 1, 720);
            short sureDk = (short) KonsolYardimcisi.tamSayiOku(scanner, "Ucus suresi (dakika, 20-1200): ", 20, 1200);
            int kapasite = KonsolYardimcisi.tamSayiOku(scanner, "Yolcu kapasitesi (10-600): ", 10, 600);
            String termStr = KonsolYardimcisi.metinOku(scanner, "Terminal Kodu (A/B/C/D): ");
            char terminal = termStr.charAt(0);
            LocalDateTime kalkisZamani = LocalDateTime.now().plusHours(saatSonra);

            Ucus ucus;
            if (tip == 1) {
                boolean hizliCheckIn = KonsolYardimcisi.evetHayirOku(scanner, "Hizli Check-In hizmeti var mi");
                ucus = new IcHatUcusu(kod, kalkis, varis, kalkisZamani, sureDk, kapasite, terminal, hizliCheckIn);
            } else {
                String gumruk = KonsolYardimcisi.metinOku(scanner, "Gumruk Kodu (or: EU-FRA): ");
                ucus = new DisHatUcusu(kod, kalkis, varis, kalkisZamani, sureDk, kapasite, terminal, gumruk);
            }
            MERKEZ.ucusEkle(ucus);
            System.out.println("Ucus basariyla eklendi: " + ucus);
        } catch (GecersizBagajVerisiException e) {
            System.out.println("Veri dogrulama hatasi: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Beklenmeyen hata: " + e.getMessage());
        }
    }

    // Ucus listesini ve istenirse 2D kargo haritasini yazdirir.
    private static void ucuslariListele(Scanner scanner) {
        KonsolYardimcisi.baslikYazdir("Aktif Ucuslar ve Kargo Bolmeleri");
        List<Ucus> ucuslar = MERKEZ.getUcuslar();
        if (ucuslar.isEmpty()) {
            System.out.println("Kayitli ucus bulunmuyor.");
            return;
        }
        System.out.println("No  | " + Ucus.TABLO_BASLIGI);
        KonsolYardimcisi.ayracCiz();
        for (int i = 0; i < ucuslar.size(); i++) {
            Ucus u = ucuslar.get(i);
            System.out.printf("%-3d | %s | Check-In: %s%n",
                    (i + 1), u, (u.checkInAcikMi() ? "Acik" : "Kapali"));
        }
        KonsolYardimcisi.ayracCiz();
        if (KonsolYardimcisi.evetHayirOku(scanner, "\nBir ucusun 2D kargo bolmesi haritasini gormek ister misiniz")) {
            String kod = KonsolYardimcisi.metinOku(scanner, "Ucus kodu: ");
            try {
                Ucus secilen = MERKEZ.ucusBul(kod);
                secilen.kargoHaritasiniYazdir();
            } catch (BagajBulunamadiException e) {
                System.out.println("Uyari: " + e.getMessage());
            }
        }
    }

    // Secilen turde yeni yolcu bagaji olusturup kaydeder.
    private static void yeniBagajKaydi(Scanner scanner) {
        KonsolYardimcisi.baslikYazdir("Yeni Yolcu ve Bagaj Kaydi");
        if (MERKEZ.getUcuslar().isEmpty()) {
            System.out.println("Once en az bir ucus tanimlamalisiniz.");
            return;
        }
        try {
            int tur = KonsolYardimcisi.tamSayiOku(scanner,
                    "Bagaj Turu (1: Standart, 2: Ozel, 3: Kirilabilir, 4: Kabin): ", 1, 4);
            String yolcuAdi = KonsolYardimcisi.metinOku(scanner, "Yolcu Adi Soyadi: ");
            String ucusKodu = KonsolYardimcisi.metinOku(scanner, "Ucus Kodu: ");
            MERKEZ.ucusBul(ucusKodu); // Ucus var mi dogrula
            double agirlik = KonsolYardimcisi.ondalikOku(scanner, "Bagaj Agirligi (kg, 0.5-50): ", 0.5, 50.0);
            byte oncelik = (byte) KonsolYardimcisi.tamSayiOku(scanner, "Oncelik Seviyesi (1-5): ", 1, 5);

            Bagaj yeniBagaj;
            switch (tur) {
                case 1:
                    int parca = KonsolYardimcisi.tamSayiOku(scanner, "Parca Sayisi (1-10): ", 1, 10);
                    boolean hizli = KonsolYardimcisi.evetHayirOku(scanner, "Hizli teslimat eklensin mi");
                    yeniBagaj = new StandartBagaj(yolcuAdi, ucusKodu, agirlik, oncelik, parca, hizli);
                    break;
                case 2:
                    double sigorta = KonsolYardimcisi.ondalikOku(scanner, "Ek Sigorta Bedeli (TL): ", 0.0, 50000.0);
                    float desi = (float) KonsolYardimcisi.ondalikOku(scanner, "Hacim (Desi): ", 1.0, 500.0);
                    yeniBagaj = new OzelBagaj(yolcuAdi, ucusKodu, agirlik, oncelik, sigorta, desi);
                    break;
                case 3:
                    double kSigorta = KonsolYardimcisi.ondalikOku(scanner, "Ek Sigorta Bedeli (TL): ", 0.0, 50000.0);
                    float kDesi = (float) KonsolYardimcisi.ondalikOku(scanner, "Hacim (Desi): ", 1.0, 500.0);
                    boolean ambalaj = KonsolYardimcisi.evetHayirOku(scanner, "Ozel koruma ambalaji gerekli mi");
                    yeniBagaj = new KirilabilirBagaj(yolcuAdi, ucusKodu, agirlik, oncelik, kSigorta, kDesi, ambalaj);
                    break;
                case 4:
                    boolean olcuUygun = KonsolYardimcisi.evetHayirOku(scanner, "Kabin olculerine uygun mu");
                    boolean dizustu = KonsolYardimcisi.evetHayirOku(scanner, "Icinde dizustu/elektronik var mi");
                    yeniBagaj = new KabinBagaji(yolcuAdi, ucusKodu, agirlik, oncelik, olcuUygun, dizustu);
                    break;
                default:
                    throw new GecersizBagajVerisiException("Gecersiz bagaj turu.");
            }

            String baslangicBandi = TakipEdilebilir.KONVEYOR_BOLGELERI[
                    Math.floorMod(Bagaj.getToplamBagajSayaci(), 3)];
            yeniBagaj.durumGuncelle(baslangicBandi, TakipEdilebilir.DURUM_KONVEYORDE);
            MERKEZ.bagajKaydet(yeniBagaj);
            System.out.println("Bagaj kaydedildi -> " + yeniBagaj.takipOzetiOlustur());
        } catch (BagajBulunamadiException e) {
            System.out.println("Ucus bulunamadi: " + e.getMessage());
        } catch (GecersizBagajVerisiException e) {
            System.out.println("Gecersiz bagaj verisi: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Islem sirasinda hata olustu: " + e.getMessage());
        }
    }

    // Takip no ile bagaj ucret dokumunu ve alt tur detayini gosterir.
    private static void polimorfikUcretIncele(Scanner scanner) {
        KonsolYardimcisi.baslikYazdir("Ekstra Bagaj Ucreti ve Bagaj Detayi");
        String takipNo = KonsolYardimcisi.metinOku(scanner, "Takip Numarasi (or: BG-1001): ");
        try {
            Bagaj bagaj = MERKEZ.bagajAra(takipNo);
            Ucretlendirilebilir ucretRef = bagaj;
            System.out.println("Bagaj Turu     : " + bagaj.bagajTurunuGetir());
            System.out.println("Ucretsiz Sinir : " + bagaj.ucretsizSinirKgGetir() + " kg");
            System.out.println("Temel Ucret    : " + String.format("%.2f TL", ucretRef.temelUcretHesapla()));
            System.out.println("Ekstra Ucret   : " + String.format("%.2f TL", ucretRef.ekstraAgirlikUcretiHesapla()));
            System.out.println("Toplam Ucret   : " + String.format("%.2f TL", ucretRef.toplamUcretGetir()));

            // Alt sinif turune gore ek bilgi goster
            if (bagaj instanceof KirilabilirBagaj) {
                KirilabilirBagaj kb = (KirilabilirBagaj) bagaj;
                System.out.println("Ozel Detay     : Kirilabilir Bagaj | Ambalaj: "
                        + (kb.isOzelAmbalajGerekliMi() ? "Evet" : "Hayir")
                        + " | Sigorta: " + kb.getEkSigortaBedeli() + " TL");
            } else if (bagaj instanceof OzelBagaj) {
                OzelBagaj ob = (OzelBagaj) bagaj;
                System.out.println("Ozel Detay     : Ozel Bagaj | Hacim: " + ob.getHacimDesi() + " desi");
            } else if (bagaj instanceof KabinBagaji) {
                KabinBagaji kab = (KabinBagaji) bagaj;
                System.out.println("Ozel Detay     : Kabin Bagaji | Olcu Uygun: " + kab.isOlcuUygunMu());
            } else if (bagaj instanceof StandartBagaj) {
                StandartBagaj sb = (StandartBagaj) bagaj;
                System.out.println("Ozel Detay     : Standart Bagaj | Parca: " + sb.getParcaSayisi());
            }

            try {
                Ucus ucus = MERKEZ.ucusBul(bagaj.getUcusKodu());
                System.out.println("Ucus Katsayili Tahmini Tutar: "
                        + String.format("%.2f TL", BagajHesaplayici.ucretHesapla(bagaj, ucus)));
            } catch (BagajBulunamadiException ignored) {
                // Ucus silinmisse temel ucret gosterilmeye devam eder
            }
        } catch (BagajBulunamadiException e) {
            System.out.println("Bulunamadi: " + e.getMessage());
        }
    }

    // Takip no veya yolcu/ucus bilgisiyle bagaj sorgular.
    private static void takipNumarasiSorgula(Scanner scanner) {
        KonsolYardimcisi.baslikYazdir("Bagaj Durum ve Konum Sorgulama");
        int mod = KonsolYardimcisi.tamSayiOku(scanner, "Arama Sekli (1: Takip No, 2: Yolcu Adi/Ucus): ", 1, 2);
        try {
            if (mod == 1) {
                String takipNo = KonsolYardimcisi.metinOku(scanner, "Takip No: ");
                TakipEdilebilir takipRef = MERKEZ.bagajAra(takipNo);
                System.out.println("Anlik Konum : " + takipRef.anlikKonumGetir());
                System.out.println("Tam Ozet    : " + takipRef.takipOzetiOlustur());
            } else {
                System.out.print("Yolcu Adi (bos birakilabilir): ");
                String ad = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
                System.out.print("Ucus Kodu (bos birakilabilir): ");
                String ucus = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
                List<Bagaj> sonuclar = MERKEZ.bagajAra(ad, ucus);
                KonsolYardimcisi.listeyiTabloYazdir(sonuclar);
            }
        } catch (BagajBulunamadiException e) {
            System.out.println("Sorgu sonucu: " + e.getMessage());
        }
    }

    // Secilen olcute gore bagajlari siralayip tablo olarak yazar.
    private static void bagajlariSiralaListele(Scanner scanner) {
        KonsolYardimcisi.baslikYazdir("Bagaj Siralama Secenekleri");
        System.out.println("1. Dogal Siralama (Comparable: Ucus Kodu -> Takip No)");
        System.out.println("2. Agirliga Gore Azalan (AgirlikComparator)");
        System.out.println("3. Toplam Ucrete ve Kayit Tarihine Gore (UcretVeTarihComparator)");
        System.out.println("4. Yolcu Adina Gore Alfabetik (Anonim Comparator Sinifi)");

        int olcut = KonsolYardimcisi.tamSayiOku(scanner, "Siralama olcutu (1-4): ", 1, 4);
        Comparator<Bagaj> comparator = null;
        if (olcut == 2) {
            comparator = new AgirlikComparator();
        } else if (olcut == 3) {
            comparator = new UcretVeTarihComparator();
        } else if (olcut == 4) {
            // Yolcu adina gore karsilastirma
            comparator = new Comparator<Bagaj>() {
                // Yolcu adina gore, esitlikte takip nosuna gore karsilastirir.
                @Override
                public int compare(Bagaj b1, Bagaj b2) {
                    int adFarki = b1.getYolcuAdi().compareToIgnoreCase(b2.getYolcuAdi());
                    if (adFarki != 0) {
                        return adFarki;
                    }
                    return b1.getTakipNo().compareTo(b2.getTakipNo());
                }
            };
        }
        List<Bagaj> sirali = MERKEZ.siraliBagajlariGetir(comparator);
        KonsolYardimcisi.listeyiTabloYazdir(sirali);
    }

    // Es zamanli tarama ve yukleme simulasyonunu calistirip son loglari yazar.
    private static void simulasyonuCalistir() {
        KonsolYardimcisi.baslikYazdir("Es Zamanli Konveyor & Ucak Yukleme Simulasyonu");
        int yuklenen = MERKEZ.transferSimulasyonuBaslat();
        if (yuklenen == 0) {
            System.out.println("Kuyrukta yuklenmeyi bekleyen yeni bagaj bulunmuyor.");
        } else {
            System.out.println("Toplam " + yuklenen + " bagaj guvenlik taramasindan gecip ucaklara yuklendi.");
            List<String> loglar = MERKEZ.getSonLoglar();
            int baslangic = Math.max(0, loglar.size() - 8);
            System.out.println("Son Konveyor Hareketleri:");
            for (int i = baslangic; i < loglar.size(); i++) {
                System.out.println("  " + loglar.get(i));
            }
        }
    }

    // Genel istatistik, ortalamalar ve 30 gunluk ucus ozetini gosterir.
    private static void istatistikVeRaporGoster() {
        KonsolYardimcisi.baslikYazdir("Sistem Istatistikleri ve Map Dagilimi");
        System.out.println(MERKEZ.istatistikOlustur());
        System.out.println("Ucus-Bagaj Haritasi Toplam Kayit (Generic): "
                + KonsolYardimcisi.icIceHaritaElemanSayisi(MERKEZ.getUcusBagajHaritasi()));
        System.out.println(MERKEZ.ucusBazliDagilimOzeti());

        List<Double> agirliklar = new ArrayList<>();
        List<Double> ucretler = new ArrayList<>();
        for (Bagaj b : MERKEZ.getTumBagajlar()) {
            agirliklar.add(b.getAgirlikKg());
            ucretler.add(b.toplamUcretGetir());
        }
        System.out.printf("Ortalama Bagaj Agirligi (? extends Number): %.2f kg%n",
                BagajHesaplayici.ortalamaDegerHesapla(agirliklar));
        System.out.printf("Ortalama Bagaj Ucreti (? extends Number)  : %.2f TL%n",
                BagajHesaplayici.ortalamaDegerHesapla(ucretler));

        LocalDate bugun = LocalDate.now();
        LocalDate otuzGunSonra = bugun.plusDays(30);
        System.out.println("\nOnumuzdeki 30 Gun Icindeki Ucuslar (" + bugun + " - " + otuzGunSonra + "):");
        List<Ucus> yakinUcuslar = new ArrayList<>();
        for (Ucus u : MERKEZ.getUcuslar()) {
            if (!u.getUcusTarihi().isBefore(bugun) && !u.getUcusTarihi().isAfter(otuzGunSonra)) {
                yakinUcuslar.add(u);
            }
        }
        BagajHesaplayici.listeOzetiYazdir(yakinUcuslar);
    }

    // Bagaj agirligini gunceller, kaydi siler veya dosyalara kaydeder.
    private static void bagajGuncelleVeyaSil(Scanner scanner) {
        KonsolYardimcisi.baslikYazdir("Bagaj Guncelleme / Silme ve Kaydetme");
        System.out.println("1. Bagaj Agirligini Guncelle");
        System.out.println("2. Bagaj Kaydini Sil");
        System.out.println("3. Mevcut Verileri Dosyaya Kaydet");
        int islem = KonsolYardimcisi.tamSayiOku(scanner, "Secim (1-3): ", 1, 3);

        try {
            if (islem == 1) {
                String takip = KonsolYardimcisi.metinOku(scanner, "Takip No: ");
                double yeniAgirlik = KonsolYardimcisi.ondalikOku(scanner, "Yeni Agirlik (kg): ", 0.5, 50.0);
                MERKEZ.bagajAgirligiGuncelle(takip, yeniAgirlik);
                System.out.println("Bagaj agirligi guncellendi.");
            } else if (islem == 2) {
                String takip = KonsolYardimcisi.metinOku(scanner, "Silinecek Takip No: ");
                MERKEZ.bagajSil(takip);
                System.out.println("Bagaj kaydi sistemden silindi.");
            }
            DosyaIslemleri.tumVerileriKaydet(MERKEZ);
            System.out.println("Degisiklikler " + DosyaIslemleri.BAGAJ_DOSYASI + " dosyasina kaydedildi.");
        } catch (BagajBulunamadiException e) {
            System.out.println("Kayit bulunamadi: " + e.getMessage());
        } catch (GecersizBagajVerisiException e) {
            System.out.println("Gecersiz veri: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Dosya yazma hatasi: " + e.getMessage());
        }
    }

    // Verileri ve gun sonu raporunu kaydedip programdan cikar.
    private static void gunSonuKaydetVeCik() {
        try {
            DosyaIslemleri.tumVerileriKaydet(MERKEZ);
            DosyaIslemleri.raporKaydet(MERKEZ);
            System.out.println("Veriler ve gun sonu raporu kaydedildi: " + DosyaIslemleri.RAPOR_DOSYASI);
        } catch (IOException e) {
            System.err.println("Cikis sirasinda dosya kaydedilemedi: " + e.getMessage());
        }
        System.out.println("AeroTrack kapatiliyor. Iyi calismalar!");
    }
}
