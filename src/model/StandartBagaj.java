package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;
import util.BagajHesaplayici;

/**
 * Standart yolcu bagajini temsil eden alt sinif.
 */
public class StandartBagaj extends Bagaj {

    private int parcaSayisi;
    private boolean hizliTeslimMi;

    /**
     * Varsayilan tek parca standart bagaj olusturur (constructor overloading + this()).
     */
    public StandartBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi)
            throws GecersizBagajVerisiException {
        this(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, 1, false);
    }

    /**
     * Parca sayisi ve hizli teslim secenegiyle standart bagaj olusturur.
     */
    public StandartBagaj(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                         int parcaSayisi, boolean hizliTeslimMi) throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi);
        setParcaSayisi(parcaSayisi);
        this.hizliTeslimMi = hizliTeslimMi;
    }

    /**
     * Dosyadan okunan kayitlar icin tam parametreli yapici.
     */
    public StandartBagaj(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                         byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                         int parcaSayisi, boolean hizliTeslimMi) throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani);
        setParcaSayisi(parcaSayisi);
        this.hizliTeslimMi = hizliTeslimMi;
    }

    @Override
    public String bagajTurunuGetir() {
        return "Standart";
    }

    @Override
    public double ucretsizSinirKgGetir() {
        return BagajHesaplayici.STANDART_SINIR_KG;
    }

    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double agirlikUcreti = BagajHesaplayici.ucretHesapla(getAgirlikKg(), ucretsizSinirKgGetir());
        double hizliTeslimBedeli = this.hizliTeslimMi ? 75.0 : 0.0;
        return agirlikUcreti + hizliTeslimBedeli;
    }

    public int getParcaSayisi() {
        return this.parcaSayisi;
    }

    public void setParcaSayisi(int parcaSayisi) throws GecersizBagajVerisiException {
        if (parcaSayisi < 1 || parcaSayisi > 10) {
            throw new GecersizBagajVerisiException("Parca sayisi 1 ile 10 arasinda olmalidir.");
        }
        this.parcaSayisi = parcaSayisi;
    }

    public boolean isHizliTeslimMi() {
        return this.hizliTeslimMi;
    }

    public void setHizliTeslimMi(boolean hizliTeslimMi) {
        this.hizliTeslimMi = hizliTeslimMi;
    }

    @Override
    public String toString() {
        return super.toString() + " | Parca:" + this.parcaSayisi
                + (this.hizliTeslimMi ? " [Hizli Teslim]" : "");
    }
}
