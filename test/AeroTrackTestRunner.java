import exception.BagajBulunamadiException;
import exception.GecersizBagajVerisiException;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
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
import service.TransferKuyrugu;
import util.BagajHesaplayici;
import util.DosyaIslemleri;
import util.KonsolYardimcisi;

/**
 * AeroTrack cekirdek davranislarini ve regresyon sinirlarini harici kutuphane olmadan dogrulayan test kosucusu.
 */
public class AeroTrackTestRunner {

    private static int gecen = 0;
    private static int kalan = 0;

    public static void main(String[] args) throws Exception {
        testExceptionVeSetterKontrolleri();
        testKalitimVePolimorfikUcret();
        testEqualsHashCodeVeSiralama();
        testTransferKuyruguVeEsZamanliYukleme();
        testDosyaOkumaYazmaRoundTrip();
        testSinirVeRegresyonKontrolleri();

        System.out.println("\n=== TEST OZETI ===");
        System.out.println("Gecen: " + gecen + ", Basarisiz: " + kalan);
        if (kalan > 0) {
            System.exit(1);
        }
    }

    private static void kontrolEt(boolean kosul, String mesaj) {
        if (kosul) {
            gecen++;
            System.out.println("[PASS] " + mesaj);
        } else {
            kalan++;
            System.err.println("[FAIL] " + mesaj);
        }
    }

    private static void testExceptionVeSetterKontrolleri() {
        boolean yakalandiAgirlik = false;
        try {
            new StandartBagaj("Ali Veli", "TK101", -5.0, (byte) 2);
        } catch (GecersizBagajVerisiException e) {
            yakalandiAgirlik = true;
        }
        kontrolEt(yakalandiAgirlik, "Negatif agirlikta GecersizBagajVerisiException firlatilmali");

        boolean yakalandiAd = false;
        try {
            new StandartBagaj("  ", "TK101", 10.0, (byte) 2);
        } catch (GecersizBagajVerisiException e) {
            yakalandiAd = true;
        }
        kontrolEt(yakalandiAd, "Bos yolcu adinda GecersizBagajVerisiException firlatilmali");

        boolean yakalandiKapasite = false;
        try {
            new IcHatUcusu("TK999", "IST", "ESB", LocalDateTime.now().plusDays(1), (short) 60, 5, 'A', false);
        } catch (GecersizBagajVerisiException e) {
            yakalandiKapasite = true;
        }
        kontrolEt(yakalandiKapasite, "Minimum altindaki ucus kapasitesinde exception firlatilmali");

        boolean yakalandiBulunamadi = false;
        try {
            HavalimaniMerkezi.getInstance().bagajAra("OLMAYAN-TAKIP-999");
        } catch (BagajBulunamadiException e) {
            yakalandiBulunamadi = true;
        }
        kontrolEt(yakalandiBulunamadi, "Olmayan takip no sorgusunda BagajBulunamadiException firlatilmali");
    }

    private static void testKalitimVePolimorfikUcret() throws GecersizBagajVerisiException {
        StandartBagaj sb = new StandartBagaj("Yusuf Kirac", "TK101", 25.0, (byte) 2);
        OzelBagaj ob = new OzelBagaj("Recep Karabulut", "TK1981", 25.0, (byte) 4, 200.0, 40.0f);
        KirilabilirBagaj kb = new KirilabilirBagaj("Ayse Demir", "TK1981", 25.0, (byte) 5, 200.0, 40.0f, true);
        KabinBagaji kab = new KabinBagaji("Mehmet Kaya", "PC204", 10.0, (byte) 1, false);

        Ucretlendirilebilir uRef = kb;
        TakipEdilebilir tRef = kb;

        kontrolEt(sb.ekstraAgirlikUcretiHesapla() > 0, "StandartBagaj 20kg uzerinde ekstra ucret uretmeli");
        kontrolEt(kb.ekstraAgirlikUcretiHesapla() > ob.ekstraAgirlikUcretiHesapla(),
                "KirilabilirBagaj super.ekstraAgirlikUcretiHesapla() uzerine ek bedel eklemeli");
        kontrolEt(uRef.toplamUcretGetir() > 0 && tRef.getTakipKodu().startsWith("BG-"),
                "Interface referanslari ucret ve takip kodunu dondurmeli");
        kontrolEt(kab.ekstraAgirlikUcretiHesapla() > 0, "KabinBagaji 8kg asiminda ekstra ucret hesaplamali");

        Ucus ic = new IcHatUcusu("TK101", "IST", "ESB", LocalDateTime.now().plusHours(5), (short) 65, 180, 'A', false);
        Ucus dis = new DisHatUcusu("TK1981", "IST", "LHR", LocalDateTime.now().plusHours(8), (short) 245, 260, 'D', "UK-LHR");
        kontrolEt(!ic.pasaportKontroluGerekliMi() && dis.pasaportKontroluGerekliMi(),
                "IcHatUcusu ve DisHatUcusu pasaport kontrolunu dogru ayirmali");
        kontrolEt(BagajHesaplayici.ortalamaDegerHesapla(List.of(10.0, 20.0, 30.0)) == 20.0,
                "Wildcard ortalamaDegerHesapla dogru calismali");
    }

    private static void testEqualsHashCodeVeSiralama() throws GecersizBagajVerisiException {
        StandartBagaj b1 = new StandartBagaj("BG-9001", "Ali", "TK200", 18.0, (byte) 1, "Check-In",
                TakipEdilebilir.DURUM_KAYIT_ALINDI, LocalDateTime.now(), 1, false);
        StandartBagaj b1Kopya = new StandartBagaj("BG-9001", "Ali", "TK200", 18.0, (byte) 1, "Check-In",
                TakipEdilebilir.DURUM_KAYIT_ALINDI, LocalDateTime.now(), 1, false);
        StandartBagaj b2 = new StandartBagaj("BG-9002", "Veli", "TK100", 28.0, (byte) 3, "Check-In",
                TakipEdilebilir.DURUM_KAYIT_ALINDI, LocalDateTime.now().minusHours(1), 2, true);

        Set<Bagaj> set = new HashSet<>();
        set.add(b1);
        set.add(b1Kopya);
        set.add(b2);
        kontrolEt(set.size() == 2, "equals/hashCode 2 kopya ve 1 farkli takipNo nesnesinde HashSet boyutunu 2 tutmali");

        List<Bagaj> liste = new ArrayList<>();
        liste.add(b1);
        liste.add(b2);
        Collections.sort(liste);
        kontrolEt(liste.get(0).getUcusKodu().equals("TK100"), "Comparable ucus koduna gore siralamali");

        liste.sort(new AgirlikComparator());
        kontrolEt(liste.get(0).getAgirlikKg() == 28.0, "AgirlikComparator agir olani basa almali");

        liste.sort(new UcretVeTarihComparator());
        kontrolEt(liste.size() == 2, "UcretVeTarihComparator hatasiz calismali");
    }

    private static void testTransferKuyruguVeEsZamanliYukleme() throws Exception {
        HavalimaniMerkezi merkez = HavalimaniMerkezi.getInstance();
        merkez.verileriSifirla();
        IcHatUcusu ucus = new IcHatUcusu("TK501", "IST", "AYT", LocalDateTime.now().plusHours(4), (short) 75, 150, 'A', false);
        merkez.ucusEkle(ucus);

        for (int i = 0; i < 6; i++) {
            StandartBagaj b = new StandartBagaj("Yolcu-" + i, "TK501", 15.0 + i, (byte) ((i % 5) + 1));
            merkez.bagajKaydet(b);
        }

        int yuklenen = merkez.transferSimulasyonuBaslat();
        kontrolEt(yuklenen == 6, "Eszamanli thread yukleme 6 bagajin tamamini kayipsiz yuklemeli (yuklenen=" + yuklenen + ")");

        TransferKuyrugu<StandartBagaj> ozelKuyruk = new TransferKuyrugu<>();
        ozelKuyruk.ekle(new StandartBagaj("Deneme", "TK501", 12.0, (byte) 1));
        kontrolEt(ozelKuyruk.boyut() == 1 && ozelKuyruk.siradakiBagajiAl() != null,
                "Generic TransferKuyrugu<T extends Bagaj> ekleme ve cekme calismali");
    }

    private static void testDosyaOkumaYazmaRoundTrip() throws Exception {
        HavalimaniMerkezi merkez = HavalimaniMerkezi.getInstance();
        merkez.verileriSifirla();
        DosyaIslemleri.tumVerileriYukle(merkez);
        int ilkUcus = merkez.getUcuslar().size();
        int ilkBagaj = merkez.getTumBagajlar().size();
        kontrolEt(ilkUcus >= 3 && ilkBagaj >= 4, "Acilis dosyalarindan en az 3 ucus ve 4 bagaj okunmali");

        File geciciRapor = new File("data" + File.separator + "test_gun_sonu.txt");
        DosyaIslemleri.raporKaydet(merkez, geciciRapor.getPath());
        kontrolEt(geciciRapor.exists() && geciciRapor.length() > 0, "Dosyaya rapor yazimi basarili olmali");
        geciciRapor.delete();
    }

    private static void testSinirVeRegresyonKontrolleri() throws Exception {
        // 1. tr-TR Locale test
        Locale onceki = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            StandartBagaj trBagaj = new StandartBagaj("Deneme Yolcu", "tk101", 12.0, (byte) 1);
            trBagaj.setDurum("yuklendi");
            kontrolEt(trBagaj.isYuklendiMi() && "TK101".equals(trBagaj.getUcusKodu()),
                    "tr-TR yerelde setDurum('yuklendi') ve ucusKodu Locale.ROOT ile bozulmamali");

            boolean hayirSonuc = true;
            try {
                hayirSonuc = KonsolYardimcisi.evetHayirOku(new Scanner("hayir\n"), "Onay");
            } catch (Exception e) {
                hayirSonuc = true;
            }
            kontrolEt(!hayirSonuc, "tr-TR yerelde 'hayir' girdisi false donmeli");
        } finally {
            Locale.setDefault(onceki);
        }

        // 2. Pipe (|) delimiter injection rejection
        boolean pipeReddedildi = false;
        try {
            new StandartBagaj("Ali|TK101", "TK101", 10.0, (byte) 1);
        } catch (GecersizBagajVerisiException e) {
            pipeReddedildi = true;
        }
        kontrolEt(pipeReddedildi, "Yolcu adinda '|' karakteri reddedilmeli");

        boolean terminalPipeReddedildi = false;
        try {
            new IcHatUcusu("TK888", "IST", "ESB", LocalDateTime.now().plusHours(4), (short) 60, 100, '|', false);
        } catch (GecersizBagajVerisiException e) {
            terminalPipeReddedildi = true;
        }
        kontrolEt(terminalPipeReddedildi, "Gecersiz terminal karakteri '|' reddedilmeli");

        // 3. NaN & Infinity bounds check
        boolean nanReddedildi = false;
        try {
            new StandartBagaj("Ali Veli", "TK101", Double.NaN, (byte) 1);
        } catch (GecersizBagajVerisiException e) {
            nanReddedildi = true;
        }
        kontrolEt(nanReddedildi, "Double.NaN agirlik reddedilmeli");

        boolean infSigortaReddedildi = false;
        try {
            new OzelBagaj("Ali Veli", "TK101", 15.0, (byte) 1, Double.POSITIVE_INFINITY, 20.0f);
        } catch (GecersizBagajVerisiException e) {
            infSigortaReddedildi = true;
        }
        kontrolEt(infSigortaReddedildi, "Double.POSITIVE_INFINITY sigorta reddedilmeli");

        // 4. Cargo bay overflow (21st bag) & reload cell occupancy
        HavalimaniMerkezi merkez = HavalimaniMerkezi.getInstance();
        merkez.verileriSifirla();
        IcHatUcusu kargoTestUcus = new IcHatUcusu("TK777", "IST", "ADB", LocalDateTime.now().plusHours(6), (short) 70, 180, 'A', false);
        merkez.ucusEkle(kargoTestUcus);
        List<StandartBagaj> yirmiBir = new ArrayList<>();
        for (int i = 0; i < 21; i++) {
            StandartBagaj b = new StandartBagaj("Yolcu-" + i, "TK777", 15.0, (byte) 1);
            yirmiBir.add(b);
            merkez.bagajKaydet(b);
        }
        int yuklenen21 = merkez.transferSimulasyonuBaslat();
        long yukluSayisi = yirmiBir.stream().filter(Bagaj::isYuklendiMi).count();
        kontrolEt(yuklenen21 == 20 && yukluSayisi == 20 && kargoTestUcus.doluKargoHucreSayisi() == 20,
                "20 hucreli kargo bolmesi 21. bagaji YUKLENDI yapmamali (yuklenen=" + yuklenen21 + ")");

        // Reload cell restore check
        merkez.verileriSifirla();
        IcHatUcusu reloadUcus = new IcHatUcusu("TK778", "IST", "ESB", LocalDateTime.now().plusHours(6), (short) 60, 120, 'B', false);
        merkez.ucusEkle(reloadUcus);
        StandartBagaj yukluKayit = new StandartBagaj("BG-8801", "Ayse", "TK778", 14.0, (byte) 2,
                "Ucak Yukleme (B1-H1)", TakipEdilebilir.DURUM_YUKLENDI, LocalDateTime.now(), 1, false);
        merkez.bagajKaydet(yukluKayit);
        String sonrakiHucre = reloadUcus.kargoHucresiAyir();
        kontrolEt(reloadUcus.doluKargoHucreSayisi() == 2 && !"B1-H1".equals(sonrakiHucre),
                "Yuklu kayit yuklendiginde B1-H1 hucreyi isgal etmeli, sonraki hucre " + sonrakiHucre);

        // 5. Defensive map copy, compareTo(null), Comparator tie-breaker & bantBolgesiSec(MIN_VALUE)
        Map<String, List<Bagaj>> haritaKopya = merkez.getUcusBagajHaritasi();
        haritaKopya.get("TK778").clear();
        kontrolEt(merkez.getUcusBagajHaritasi().get("TK778").size() == 1,
                "getUcusBagajHaritasi derin kopya donmeli");

        boolean npeFirlatildi = false;
        try {
            yukluKayit.compareTo(null);
        } catch (NullPointerException e) {
            npeFirlatildi = true;
        }
        kontrolEt(npeFirlatildi, "compareTo(null) NullPointerException firlatmali");

        LocalDateTime ayniZaman = LocalDateTime.now();
        StandartBagaj es1 = new StandartBagaj("BG-8802", "Veli", "TK778", 10.0, (byte) 1, "Check-In",
                TakipEdilebilir.DURUM_KAYIT_ALINDI, ayniZaman, 1, false);
        StandartBagaj es2 = new StandartBagaj("BG-8803", "Veli", "TK778", 10.0, (byte) 1, "Check-In",
                TakipEdilebilir.DURUM_KAYIT_ALINDI, ayniZaman, 1, false);
        kontrolEt(new UcretVeTarihComparator().compare(es1, es2) != 0,
                "UcretVeTarihComparator esit ucret ve tarihte takipNo ile sifir disi sira donmeli");

        boolean minValueGuvenli = false;
        try {
            String bolge = BagajHesaplayici.bantBolgesiSec(Integer.MIN_VALUE);
            minValueGuvenli = bolge != null && !bolge.isEmpty();
        } catch (Exception e) {
            minValueGuvenli = false;
        }
        kontrolEt(minValueGuvenli, "bantBolgesiSec(Integer.MIN_VALUE) tasmasiz calismali");

        // 6. bagajSil frees occupied 2D cargo cell so next loaded bag reuses B1-H1
        merkez.verileriSifirla();
        IcHatUcusu silmeUcus = new IcHatUcusu("TK779", "IST", "AYT", LocalDateTime.now().plusHours(6), (short) 70, 120, 'C', false);
        merkez.ucusEkle(silmeUcus);
        StandartBagaj silinecek = new StandartBagaj("BG-8810", "Can", "TK779", 14.0, (byte) 1,
                "Ucak Yukleme (B1-H1)", TakipEdilebilir.DURUM_YUKLENDI, LocalDateTime.now(), 1, false);
        merkez.bagajKaydet(silinecek);
        merkez.bagajSil("BG-8810");
        String yenidenKullanilan = silmeUcus.kargoHucresiAyir();
        kontrolEt("B1-H1".equals(yenidenKullanilan) && silmeUcus.doluKargoHucreSayisi() == 1,
                "bagajSil() yuklu bagajin B1-H1 kargo hucresini bosaltmali (donen=" + yenidenKullanilan + ")");

        // 7. setYuklendiMi() keeps durum synchronized with yuklendiMi
        StandartBagaj durumTest = new StandartBagaj("Deneme", "TK779", 10.0, (byte) 1);
        durumTest.setYuklendiMi(true);
        boolean yukluSenkron = TakipEdilebilir.DURUM_YUKLENDI.equals(durumTest.getDurum()) && durumTest.isYuklendiMi();
        durumTest.setYuklendiMi(false);
        boolean geriSenkron = TakipEdilebilir.DURUM_KAYIT_ALINDI.equals(durumTest.getDurum()) && !durumTest.isYuklendiMi();
        kontrolEt(yukluSenkron && geriSenkron, "setYuklendiMi() durum alanini senkronize etmeli");
    }
}
