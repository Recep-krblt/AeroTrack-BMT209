package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

// Ic ve dis hat ucuslari icin ortak alanlar ve 4x5 kargo bolmesi yonetimi.
public abstract class Ucus {

    public static final int KARGO_SATIR = 4;
    public static final int KARGO_SUTUN = 5;
    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    public static final String TABLO_BASLIGI =
            "Ucus    | Tur     | Guzergah   | Kalkis Zamani    | Sure    | Term | Kargo | Ek Bilgi / Check-In";

    private static int toplamUcusSayaci = 0;

    private final String ucusKodu;
    private String kalkisHavalimani;
    private String varisHavalimani;
    private LocalDateTime kalkisZamani;
    private LocalDate ucusTarihi;
    private short ucusSuresiDk;
    private int kapasite;
    private char terminalKodu;
    private boolean aktifMi;
    private final boolean[][] ucakKargoBolmesi;

    // Yeni ucus olusturur ve bos kargo matrisini hazirlar.
    protected Ucus(String ucusKodu, String kalkisHavalimani, String varisHavalimani,
                   LocalDateTime kalkisZamani, short ucusSuresiDk, int kapasite, char terminalKodu)
            throws GecersizBagajVerisiException {
        Bagaj.metinGuvenligiDogrula(ucusKodu, "Ucus kodu");
        if (ucusKodu.trim().length() < 3) {
            throw new GecersizBagajVerisiException("Ucus kodu en az 3 karakter olmalidir.");
        }
        this.ucusKodu = ucusKodu.trim().toUpperCase(Locale.ROOT);
        setKalkisHavalimani(kalkisHavalimani);
        setVarisHavalimani(varisHavalimani);
        this.kalkisZamani = (kalkisZamani != null) ? kalkisZamani : LocalDateTime.now().plusHours(3);
        this.ucusTarihi = this.kalkisZamani.toLocalDate();
        setUcusSuresiDk(ucusSuresiDk);
        setKapasite(kapasite);
        setTerminalKodu(terminalKodu);
        this.aktifMi = true;
        this.ucakKargoBolmesi = new boolean[KARGO_SATIR][KARGO_SUTUN];
        toplamUcusSayaci++;
    }

    // Toplam olusturulan ucus sayisini dondurur.
    public static int getToplamUcusSayaci() {
        return toplamUcusSayaci;
    }

    // Ucus tip adini (Ic Hat / Dis Hat) dondurur.
    public abstract String ucusTipiGetir();

    // Ucus tipine gore bagaj ucret katsayisini dondurur.
    public abstract double bagajKatsayisiGetir();

    // Pasaport kontrolu gerekip gerekmedigini belirtir.
    public abstract boolean pasaportKontroluGerekliMi();

    // Mevcut bagaj sayisi kapasiteyi asmiyorsa true doner.
    protected boolean yolcuSayisiDogrula(int mevcutBagajSayisi) {
        return mevcutBagajSayisi < this.kapasite;
    }

    // Kalkisa 45 dk veya daha fazla varsa check-in acik kabul edilir.
    public boolean checkInAcikMi() {
        LocalDateTime simdi = LocalDateTime.now();
        LocalDateTime kapanis = this.kalkisZamani.minusMinutes(45);
        return simdi.isBefore(kapanis) && this.aktifMi;
    }

    // Kalkis zamanina ucus suresini ekleyerek tahmini varisi dondurur.
    public LocalDateTime tahminiVarisZamaniGetir() {
        return this.kalkisZamani.plusMinutes(this.ucusSuresiDk);
    }

    // Kargo bolmesinde bos olan ilk hucreyi ayirir; doluysa null doner.
    public synchronized String kargoHucresiAyir() {
        for (int satir = 0; satir < ucakKargoBolmesi.length; satir++) {
            for (int sutun = 0; sutun < ucakKargoBolmesi[satir].length; sutun++) {
                if (!ucakKargoBolmesi[satir][sutun]) {
                    ucakKargoBolmesi[satir][sutun] = true;
                    return "B" + (satir + 1) + "-H" + (sutun + 1);
                }
            }
        }
        return null;
    }

    // Dosyadan yuklenen bagajin kayitli hucre etiketini (or: B1-H1) dolu isaretler.
    public synchronized boolean kargoHucresiIsgalEt(String konumMetni) {
        int[] koordinat = hucreKoordinatiCoz(konumMetni);
        if (koordinat == null) {
            return false;
        }
        ucakKargoBolmesi[koordinat[0]][koordinat[1]] = true;
        return true;
    }

    // Silinen yuklu bagajin hucre yerini tekrar bosaltir.
    public synchronized boolean kargoHucresiBosalt(String konumMetni) {
        int[] koordinat = hucreKoordinatiCoz(konumMetni);
        if (koordinat == null || !ucakKargoBolmesi[koordinat[0]][koordinat[1]]) {
            return false;
        }
        ucakKargoBolmesi[koordinat[0]][koordinat[1]] = false;
        return true;
    }

    // Konum metnindeki Bx-Hy etiketini satir ve sutun indeksine cevirir.
    private int[] hucreKoordinatiCoz(String konumMetni) {
        if (konumMetni == null) {
            return null;
        }
        int bIndeks = konumMetni.indexOf('B');
        int tireIndeks = konumMetni.indexOf("-H", bIndeks);
        if (bIndeks < 0 || tireIndeks < 0) {
            return null;
        }
        try {
            int satir = Integer.parseInt(konumMetni.substring(bIndeks + 1, tireIndeks).trim()) - 1;
            int bitis = tireIndeks + 2;
            while (bitis < konumMetni.length() && Character.isDigit(konumMetni.charAt(bitis))) {
                bitis++;
            }
            int sutun = Integer.parseInt(konumMetni.substring(tireIndeks + 2, bitis)) - 1;
            if (satir >= 0 && satir < KARGO_SATIR && sutun >= 0 && sutun < KARGO_SUTUN) {
                return new int[] { satir, sutun };
            }
        } catch (NumberFormatException ignored) {
            return null;
        }
        return null;
    }

    // Kargo bolmesi doluluk tablosunu konsola yazdirir.
    public synchronized void kargoHaritasiniYazdir() {
        System.out.println("  Kargo Bolmesi Haritasi (" + this.ucusKodu + "):");
        System.out.print("             ");
        for (int sutun = 0; sutun < KARGO_SUTUN; sutun++) {
            System.out.printf("Sutun%d ", sutun + 1);
        }
        System.out.println();
        for (int i = 0; i < ucakKargoBolmesi.length; i++) {
            System.out.print("    Bolum " + (i + 1) + ": ");
            for (int j = 0; j < ucakKargoBolmesi[i].length; j++) {
                System.out.print(ucakKargoBolmesi[i][j] ? "[DOLU] " : "[BOS ] ");
            }
            System.out.println();
        }
    }

    // Kargo bolmesindeki dolu hucre sayisini dondurur.
    public synchronized int doluKargoHucreSayisi() {
        int sayac = 0;
        for (int i = 0; i < ucakKargoBolmesi.length; i++) {
            for (int j = 0; j < ucakKargoBolmesi[i].length; j++) {
                if (ucakKargoBolmesi[i][j]) {
                    sayac++;
                }
            }
        }
        return sayac;
    }

    // Ucus kodunu dondurur.
    public String getUcusKodu() {
        return this.ucusKodu;
    }

    // Kalkis havalimani kodunu dondurur.
    public String getKalkisHavalimani() {
        return this.kalkisHavalimani;
    }

    // Kalkis havalimani kodunu dogrulayip buyuk harfle kaydeder.
    public void setKalkisHavalimani(String kalkisHavalimani) throws GecersizBagajVerisiException {
        Bagaj.metinGuvenligiDogrula(kalkisHavalimani, "Kalkis havalimani");
        if (kalkisHavalimani.trim().length() < 3) {
            throw new GecersizBagajVerisiException("Kalkis havalimani kodu en az 3 karakter olmalidir.");
        }
        this.kalkisHavalimani = kalkisHavalimani.trim().toUpperCase(Locale.ROOT);
    }

    // Varis havalimani kodunu dondurur.
    public String getVarisHavalimani() {
        return this.varisHavalimani;
    }

    // Varis havalimani kodunu dogrulayip buyuk harfle kaydeder.
    public void setVarisHavalimani(String varisHavalimani) throws GecersizBagajVerisiException {
        Bagaj.metinGuvenligiDogrula(varisHavalimani, "Varis havalimani");
        if (varisHavalimani.trim().length() < 3) {
            throw new GecersizBagajVerisiException("Varis havalimani kodu en az 3 karakter olmalidir.");
        }
        this.varisHavalimani = varisHavalimani.trim().toUpperCase(Locale.ROOT);
    }

    // Planlanan kalkis tarih-saatini dondurur.
    public LocalDateTime getKalkisZamani() {
        return this.kalkisZamani;
    }

    // Kalkis zamanini ve buna bagli ucus tarihini gunceller.
    public void setKalkisZamani(LocalDateTime kalkisZamani) {
        if (kalkisZamani != null) {
            this.kalkisZamani = kalkisZamani;
            this.ucusTarihi = kalkisZamani.toLocalDate();
        }
    }

    // Ucusun yalnizca tarih kismini dondurur.
    public LocalDate getUcusTarihi() {
        return this.ucusTarihi;
    }

    // Ucus suresini dakika olarak dondurur.
    public short getUcusSuresiDk() {
        return this.ucusSuresiDk;
    }

    // Ucus suresini 1-1500 dk araliginda dogrulayip atar.
    public void setUcusSuresiDk(short ucusSuresiDk) throws GecersizBagajVerisiException {
        if (ucusSuresiDk <= 0 || ucusSuresiDk > 1500) {
            throw new GecersizBagajVerisiException("Ucus suresi 1 ile 1500 dakika arasinda olmalidir.");
        }
        this.ucusSuresiDk = ucusSuresiDk;
    }

    // Yolcu kapasitesini dondurur.
    public int getKapasite() {
        return this.kapasite;
    }

    // Yolcu kapasitesini 10-600 araliginda dogrulayip atar.
    public void setKapasite(int kapasite) throws GecersizBagajVerisiException {
        if (kapasite < 10 || kapasite > 600) {
            throw new GecersizBagajVerisiException("Ucus kapasitesi 10 ile 600 arasinda olmalidir.");
        }
        this.kapasite = kapasite;
    }

    // Terminal harfini dondurur.
    public char getTerminalKodu() {
        return this.terminalKodu;
    }

    // Terminal kodunun A-Z arasi bir harf oldugunu kontrol edip atar.
    public void setTerminalKodu(char terminalKodu) throws GecersizBagajVerisiException {
        char buyuk = Character.toUpperCase(terminalKodu);
        if (buyuk < 'A' || buyuk > 'Z') {
            throw new GecersizBagajVerisiException("Terminal kodu A-Z arasinda bir harf olmalidir.");
        }
        this.terminalKodu = buyuk;
    }

    // Ucusun aktif olup olmadigini dondurur.
    public boolean isAktifMi() {
        return this.aktifMi;
    }

    // Ucusun aktiflik durumunu gunceller.
    public void setAktifMi(boolean aktifMi) {
        this.aktifMi = aktifMi;
    }

    // Ucus koduna gore esitlik kontrolu yapar.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Ucus)) {
            return false;
        }
        Ucus diger = (Ucus) obj;
        return Objects.equals(this.ucusKodu, diger.ucusKodu);
    }

    // Ucus kodundan hash kodu uretir.
    @Override
    public int hashCode() {
        return Objects.hash(this.ucusKodu);
    }

    // Ucus ozetini tablo satiri biciminde dondurur.
    @Override
    public String toString() {
        return String.format("%-7s | %-7s | %s -> %-3s | %-16s | %4d dk | %-4c | %2d/%-2d",
                this.ucusKodu, ucusTipiGetir(), this.kalkisHavalimani, this.varisHavalimani,
                this.kalkisZamani.format(TARIH_FORMATI), this.ucusSuresiDk, this.terminalKodu,
                doluKargoHucreSayisi(), KARGO_SATIR * KARGO_SUTUN);
    }
}
