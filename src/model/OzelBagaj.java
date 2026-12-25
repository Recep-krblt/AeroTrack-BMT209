package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

// Ek sigorta ve hacim olcumu gereken ozel bagaj sinifi.
public class OzelBagaj extends Bagaj {

    private double ekSigortaBedeli;
    private float hacimDesi;

    // Yeni ozel bagaj olusturur.
    public OzelBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                     double ekSigortaBedeli, float hacimDesi) throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi);
        setEkSigortaBedeli(ekSigortaBedeli);
        setHacimDesi(hacimDesi);
    }

    // Dosyadan okunan ozel bagaj kaydi icin yapici.
    public OzelBagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                     byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                     double ekSigortaBedeli, float hacimDesi) throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani);
        setEkSigortaBedeli(ekSigortaBedeli);
        setHacimDesi(hacimDesi);
    }

    // Bagaj tur adini "Ozel" olarak dondurur.
    @Override
    public String bagajTurunuGetir() {
        return "Ozel";
    }

    // Ozel bagaj ucretsiz agirlik sinirini dondurur.
    @Override
    public double ucretsizSinirKgGetir() {
        return OZEL_SINIR_KG;
    }

    // Agirlik asimi, sigorta ve hacim (desi) bedelini hesaplar.
    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double agirlikUcreti = ekstraAgirlikHesapla(getAgirlikKg(), ucretsizSinirKgGetir(), 1.15);
        double hacimUcreti = (this.hacimDesi > 40.0f) ? (this.hacimDesi - 40.0f) * 5.0 : 0.0;
        return agirlikUcreti + this.ekSigortaBedeli + hacimUcreti;
    }

    // Ek sigorta bedelini (TL) dondurur.
    public double getEkSigortaBedeli() {
        return this.ekSigortaBedeli;
    }

    // Sigorta bedelini 0-50000 TL araliginda dogrulayip atar.
    public void setEkSigortaBedeli(double ekSigortaBedeli) throws GecersizBagajVerisiException {
        if (!Double.isFinite(ekSigortaBedeli) || ekSigortaBedeli < 0.0 || ekSigortaBedeli > 50000.0) {
            throw new GecersizBagajVerisiException("Ek sigorta bedeli 0 ile 50000 TL arasinda sonlu bir sayi olmalidir.");
        }
        this.ekSigortaBedeli = ekSigortaBedeli;
    }

    // Bagajin hacmini (desi) dondurur.
    public float getHacimDesi() {
        return this.hacimDesi;
    }

    // Hacim (desi) degerini 0-500 araliginda dogrulayip atar.
    public void setHacimDesi(float hacimDesi) throws GecersizBagajVerisiException {
        if (!Float.isFinite(hacimDesi) || hacimDesi <= 0.0f || hacimDesi > 500.0f) {
            throw new GecersizBagajVerisiException("Hacim (desi) 0 ile 500 arasinda sonlu bir sayi olmalidir.");
        }
        this.hacimDesi = hacimDesi;
    }

    // Sigorta ve desi bilgisiyle bagaj satirini dondurur.
    @Override
    public String toString() {
        return super.toString() + String.format(" | Sigorta:%.1f TL | Desi:%.1f",
                this.ekSigortaBedeli, this.hacimDesi);
    }
}
