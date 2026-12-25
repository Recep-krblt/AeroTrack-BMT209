package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

// Standart yolcu bagaji sinifi.
public class StandartBagaj extends Bagaj {

    private int parcaSayisi;
    private boolean hizliTeslimMi;

    // Tek parca, normal teslim standart bagaj olusturur.
    public StandartBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi)
            throws GecersizBagajVerisiException {
        this(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, 1, false);
    }

    // Parca sayisi ve hizli teslim secenegiyle olusturur.
    public StandartBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                         int parcaSayisi, boolean hizliTeslimMi) throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi);
        setParcaSayisi(parcaSayisi);
        this.hizliTeslimMi = hizliTeslimMi;
    }

    // Dosyadan okunan kayitlar icin yapici.
    public StandartBagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                         byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                         int parcaSayisi, boolean hizliTeslimMi) throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani);
        setParcaSayisi(parcaSayisi);
        this.hizliTeslimMi = hizliTeslimMi;
    }

    // Bagaj tur adini "Standart" olarak dondurur.
    @Override
    public String bagajTurunuGetir() {
        return "Standart";
    }

    // Standart bagaj ucretsiz agirlik sinirini dondurur.
    @Override
    public double ucretsizSinirKgGetir() {
        return STANDART_SINIR_KG;
    }

    // Agirlik asimi ve varsa hizli teslim ucretini hesaplar.
    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double agirlikUcreti = ekstraAgirlikHesapla(getAgirlikKg(), ucretsizSinirKgGetir(), 1.0);
        double hizliTeslimBedeli = this.hizliTeslimMi ? 75.0 : 0.0;
        return agirlikUcreti + hizliTeslimBedeli;
    }

    // Bagaj parca sayisini dondurur.
    public int getParcaSayisi() {
        return this.parcaSayisi;
    }

    // Parca sayisini 1-10 araliginda dogrulayip atar.
    public void setParcaSayisi(int parcaSayisi) throws GecersizBagajVerisiException {
        if (parcaSayisi < 1 || parcaSayisi > 10) {
            throw new GecersizBagajVerisiException("Parca sayisi 1 ile 10 arasinda olmalidir.");
        }
        this.parcaSayisi = parcaSayisi;
    }

    // Hizli teslimat secili mi dondurur.
    public boolean isHizliTeslimMi() {
        return this.hizliTeslimMi;
    }

    // Hizli teslimat secenegini gunceller.
    public void setHizliTeslimMi(boolean hizliTeslimMi) {
        this.hizliTeslimMi = hizliTeslimMi;
    }

    // Parca sayisi ve teslim etiketiyle bagaj satirini dondurur.
    @Override
    public String toString() {
        return super.toString() + " | Parca:" + this.parcaSayisi
                + (this.hizliTeslimMi ? " [Hizli Teslim]" : "");
    }
}
