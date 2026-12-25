package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

// Hassas tasima ve ozel ambalaj gerektiren kirilabilir bagaj sinifi.
public class KirilabilirBagaj extends OzelBagaj {

    private static final double KIRILABILIR_ELLECLEME_UCRETI = 180.0;
    private boolean ozelAmbalajGerekliMi;

    // Yeni kirilabilir bagaj olusturur.
    public KirilabilirBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                            double ekSigortaBedeli, float hacimDesi, boolean ozelAmbalajGerekliMi)
            throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, ekSigortaBedeli, hacimDesi);
        this.ozelAmbalajGerekliMi = ozelAmbalajGerekliMi;
    }

    // Dosyadan okunan kirilabilir bagaj kaydi icin yapici.
    public KirilabilirBagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                            byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                            double ekSigortaBedeli, float hacimDesi, boolean ozelAmbalajGerekliMi)
            throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani,
                ekSigortaBedeli, hacimDesi);
        this.ozelAmbalajGerekliMi = ozelAmbalajGerekliMi;
    }

    // Bagaj tur adini "Kirilabilir" olarak dondurur.
    @Override
    public String bagajTurunuGetir() {
        return "Kirilabilir";
    }

    // OzelBagaj hesabinin ustune ellecleme ve ambalaj bedelini ekler.
    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double ustSinifEkstra = super.ekstraAgirlikUcretiHesapla();
        double ambalajUcreti = this.ozelAmbalajGerekliMi ? 95.0 : 0.0;
        return ustSinifEkstra + KIRILABILIR_ELLECLEME_UCRETI + ambalajUcreti;
    }

    // Ozel koruma ambalaji gerekip gerekmedigini dondurur.
    public boolean isOzelAmbalajGerekliMi() {
        return this.ozelAmbalajGerekliMi;
    }

    // Ozel ambalaj tercihini gunceller.
    public void setOzelAmbalajGerekliMi(boolean ozelAmbalajGerekliMi) {
        this.ozelAmbalajGerekliMi = ozelAmbalajGerekliMi;
    }

    // Kirilabilir etiketiyle bagaj satirini dondurur.
    @Override
    public String toString() {
        return super.toString() + " | [KIRILABILIR" + (this.ozelAmbalajGerekliMi ? "+Ambalaj" : "") + "]";
    }
}
