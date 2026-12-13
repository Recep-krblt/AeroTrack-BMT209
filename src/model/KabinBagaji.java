package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;
import util.BagajHesaplayici;

/**
 * Ucak kabinine alinan el bagajini temsil eden alt sinif.
 */
public class KabinBagaji extends Bagaj {

    private boolean olcuUygunMu;
    private boolean dizustuVarMi;

    /**
     * Kisa yapici: dizustu bilgisi varsayilan false kabul edilir.
     */
    public KabinBagaji(String yolcuAdi, String ucusKodu, double agirlikKg,
                       byte oncelikSeviyesi, boolean olcuUygunMu) throws GecersizBagajVerisiException {
        this(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, olcuUygunMu, false);
    }

    /**
     * Kabin bagaji icin tam parametrelerle yeni kayit olusturur.
     */
    public KabinBagaji(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                       boolean olcuUygunMu, boolean dizustuVarMi) throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi);
        this.olcuUygunMu = olcuUygunMu;
        this.dizustuVarMi = dizustuVarMi;
    }

    /**
     * Dosyadan okunan kabin bagajlari icin yapici.
     */
    public KabinBagaji(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                       byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                       boolean olcuUygunMu, boolean dizustuVarMi) throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani);
        this.olcuUygunMu = olcuUygunMu;
        this.dizustuVarMi = dizustuVarMi;
    }

    @Override
    public String bagajTurunuGetir() {
        return "Kabin";
    }

    @Override
    public double ucretsizSinirKgGetir() {
        return BagajHesaplayici.KABIN_SINIR_KG;
    }

    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double agirlikFarki = BagajHesaplayici.ucretHesapla(getAgirlikKg(), ucretsizSinirKgGetir(), 1.25);
        double olcuCezasi = this.olcuUygunMu ? 0.0 : 150.0;
        return agirlikFarki + olcuCezasi;
    }

    public boolean isOlcuUygunMu() {
        return this.olcuUygunMu;
    }

    public void setOlcuUygunMu(boolean olcuUygunMu) {
        this.olcuUygunMu = olcuUygunMu;
    }

    public boolean isDizustuVarMi() {
        return this.dizustuVarMi;
    }

    public void setDizustuVarMi(boolean dizustuVarMi) {
        this.dizustuVarMi = dizustuVarMi;
    }

    @Override
    public String toString() {
        return super.toString() + " | Olcu:" + (this.olcuUygunMu ? "Uygun" : "Asimli")
                + (this.dizustuVarMi ? " [Elektronik]" : "");
    }
}
