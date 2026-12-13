package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

/**
 * Ozel tasima ve ambalaj gerektiren kirilabilir bagaj sinifi (3. seviye kalitim: Bagaj -> OzelBagaj -> KirilabilirBagaj).
 */
public class KirilabilirBagaj extends OzelBagaj {

    private static final double KIRILABILIR_ELLECLEME_UCRETI = 180.0;
    private boolean ozelAmbalajGerekliMi;

    /**
     * Yeni kirilabilir bagaj olusturur.
     */
    public KirilabilirBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                            double ekSigortaBedeli, float hacimDesi, boolean ozelAmbalajGerekliMi)
            throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, ekSigortaBedeli, hacimDesi);
        this.ozelAmbalajGerekliMi = ozelAmbalajGerekliMi;
    }

    /**
     * Dosyadan okunan kirilabilir bagaj kaydi icin tam parametreli yapici.
     */
    public KirilabilirBagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                            byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                            double ekSigortaBedeli, float hacimDesi, boolean ozelAmbalajGerekliMi)
            throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani,
                ekSigortaBedeli, hacimDesi);
        this.ozelAmbalajGerekliMi = ozelAmbalajGerekliMi;
    }

    @Override
    public String bagajTurunuGetir() {
        return "Kirilabilir";
    }

    /**
     * Ust sinifin ekstra ucret hesabini super ile cagirarak kirilabilir ellecleme ve ambalaj bedelini ekler.
     */
    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double ustSinifEkstra = super.ekstraAgirlikUcretiHesapla();
        double ambalajUcreti = this.ozelAmbalajGerekliMi ? 95.0 : 0.0;
        return ustSinifEkstra + KIRILABILIR_ELLECLEME_UCRETI + ambalajUcreti;
    }

    public boolean isOzelAmbalajGerekliMi() {
        return this.ozelAmbalajGerekliMi;
    }

    public void setOzelAmbalajGerekliMi(boolean ozelAmbalajGerekliMi) {
        this.ozelAmbalajGerekliMi = ozelAmbalajGerekliMi;
    }

    @Override
    public String toString() {
        return super.toString() + " | [KIRILABILIR" + (this.ozelAmbalajGerekliMi ? "+Ambalaj" : "") + "]";
    }
}
