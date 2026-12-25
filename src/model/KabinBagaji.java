package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

// Ucak kabinine alinan el bagaji sinifi.
public class KabinBagaji extends Bagaj {

    private boolean olcuUygunMu;
    private boolean dizustuVarMi;

    // Dizustu secenegi belirtilmeden kabin bagaji olusturur.
    public KabinBagaji(String yolcuAdi, String ucusKodu, double agirlikKg,
                       byte oncelikSeviyesi, boolean olcuUygunMu) throws GecersizBagajVerisiException {
        this(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, olcuUygunMu, false);
    }

    // Tum bilgileriyle kabin bagaji olusturur.
    public KabinBagaji(String yolcuAdi, String ucusKodu, double agirlikKg, byte oncelikSeviyesi,
                       boolean olcuUygunMu, boolean dizustuVarMi) throws GecersizBagajVerisiException {
        super(yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi);
        this.olcuUygunMu = olcuUygunMu;
        this.dizustuVarMi = dizustuVarMi;
    }

    // Dosyadan okunan kabin bagajlari icin yapici.
    public KabinBagaji(String takipNo, String yolcuAdi, String ucusKodu, double agirlikKg,
                       byte oncelikSeviyesi, String konum, String durum, LocalDateTime kayitZamani,
                       boolean olcuUygunMu, boolean dizustuVarMi) throws GecersizBagajVerisiException {
        super(takipNo, yolcuAdi, ucusKodu, agirlikKg, oncelikSeviyesi, konum, durum, kayitZamani);
        this.olcuUygunMu = olcuUygunMu;
        this.dizustuVarMi = dizustuVarMi;
    }

    // Bagaj tur adini "Kabin" olarak dondurur.
    @Override
    public String bagajTurunuGetir() {
        return "Kabin";
    }

    // Kabin bagaji ucretsiz agirlik sinirini dondurur.
    @Override
    public double ucretsizSinirKgGetir() {
        return KABIN_SINIR_KG;
    }

    // Sinir asimi ve varsa olcu cezasini hesaplar.
    @Override
    public double ekstraAgirlikUcretiHesapla() {
        double agirlikFarki = ekstraAgirlikHesapla(getAgirlikKg(), ucretsizSinirKgGetir(), 1.25);
        double olcuCezasi = this.olcuUygunMu ? 0.0 : 150.0;
        return agirlikFarki + olcuCezasi;
    }

    // Kabin olculerine uygunluk bilgisini dondurur.
    public boolean isOlcuUygunMu() {
        return this.olcuUygunMu;
    }

    // Olcu uygunluk durumunu gunceller.
    public void setOlcuUygunMu(boolean olcuUygunMu) {
        this.olcuUygunMu = olcuUygunMu;
    }

    // Icinde dizustu veya elektronik cihaz olup olmadigini dondurur.
    public boolean isDizustuVarMi() {
        return this.dizustuVarMi;
    }

    // Dizustu/elektronik durumunu gunceller.
    public void setDizustuVarMi(boolean dizustuVarMi) {
        this.dizustuVarMi = dizustuVarMi;
    }

    // Olcu ve elektronik etiketiyle bagaj satirini dondurur.
    @Override
    public String toString() {
        return super.toString() + " | Olcu:" + (this.olcuUygunMu ? "Uygun" : "Asimli")
                + (this.dizustuVarMi ? " [Elektronik]" : "");
    }
}
