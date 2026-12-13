package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

/**
 * Ek sigorta ve hacim olcumu gerektiren ozel bagaj sinifi (2. seviye kalitim).
 */
public class OzelBagaj extends Bagaj {

    private double ekSigortaBedeli;
    private float hacimDesi;

    /**
     * Yeni ozel bagaj kaydi olusturur.
     */
    public OzelBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                     double ekSigortaBedeli, float hacimDesi) throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi);
        setEkSigortaBedeli(ekSigortaBedeli);
        setHacimDesi(hacimDesi);
    }

    /**
     * Dosyadan okunan ozel bagaj kaydi icin tam parametreli yapici.
     */
    public OzelBagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                     byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                     double ekSigortaBedeli, float hacimDesi) throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani);
        setEkSigortaBedeli(ekSigortaBedeli);
        setHacimDesi(hacimDesi);
    }

    @Override
    public String bagajTurunuGetir() {
        return "Ozel";
    }

    @Override
    public double ucretsizSinirKgGetir() {
        return OZEL_SINIR_KG;
    }

    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double agirlikUcreti = ekstraAgirlikHesapla(getAgirlikKg(), ucretsizSinirKgGetir(), 1.15);
        double hacimUcreti = (this.hacimDesi > 40.0f) ? (this.hacimDesi - 40.0f) * 5.0 : 0.0;
        return agirlikUcreti + this.ekSigortaBedeli + hacimUcreti;
    }

    public double getEkSigortaBedeli() {
        return this.ekSigortaBedeli;
    }

    public void setEkSigortaBedeli(double ekSigortaBedeli) throws GecersizBagajVerisiException {
        if (!Double.isFinite(ekSigortaBedeli) || ekSigortaBedeli < 0.0 || ekSigortaBedeli > 50000.0) {
            throw new GecersizBagajVerisiException("Ek sigorta bedeli 0 ile 50000 TL arasinda sonlu bir sayi olmalidir.");
        }
        this.ekSigortaBedeli = ekSigortaBedeli;
    }

    public float getHacimDesi() {
        return this.hacimDesi;
    }

    public void setHacimDesi(float hacimDesi) throws GecersizBagajVerisiException {
        if (!Float.isFinite(hacimDesi) || hacimDesi <= 0.0f || hacimDesi > 500.0f) {
            throw new GecersizBagajVerisiException("Hacim (desi) 0 ile 500 arasinda sonlu bir sayi olmalidir.");
        }
        this.hacimDesi = hacimDesi;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Sigorta:%.1f TL | Desi:%.1f",
                this.ekSigortaBedeli, this.hacimDesi);
    }
}
