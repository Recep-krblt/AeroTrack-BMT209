package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

// Yurt ici ucus sinifi.
public class IcHatUcusu extends Ucus {

    private boolean hizliCheckInVarMi;

    // Hizli check-in olmadan ic hat ucusu olusturur.
    public IcHatUcusu(String ucusKodu, String kalkisHavalimani, String varisHavalimani,
                      LocalDateTime kalkisZamani, short ucusSuresiDk, int kapasite, char terminalKodu)
            throws GecersizBagajVerisiException {
        this(ucusKodu, kalkisHavalimani, varisHavalimani, kalkisZamani, ucusSuresiDk, kapasite, terminalKodu, false);
    }

    // Tum bilgileriyle ic hat ucusu olusturur.
    public IcHatUcusu(String ucusKodu, String kalkisHavalimani, String varisHavalimani,
                      LocalDateTime kalkisZamani, short ucusSuresiDk, int kapasite,
                      char terminalKodu, boolean hizliCheckInVarMi) throws GecersizBagajVerisiException {
        super(ucusKodu, kalkisHavalimani, varisHavalimani, kalkisZamani, ucusSuresiDk, kapasite, terminalKodu);
        this.hizliCheckInVarMi = hizliCheckInVarMi;
    }

    // Ucus tipini "Ic Hat" olarak dondurur.
    @Override
    public String ucusTipiGetir() {
        return "Ic Hat";
    }

    // Ic hat bagaj katsayisini dondurur.
    @Override
    public double bagajKatsayisiGetir() {
        return 1.0;
    }

    // Ic hat ucuslarda pasaport kontrolu gerekmedigini bildirir.
    @Override
    public boolean pasaportKontroluGerekliMi() {
        return false;
    }

    // Hizli check-in hizmeti olup olmadigini dondurur.
    public boolean isHizliCheckInVarMi() {
        return this.hizliCheckInVarMi;
    }

    // Hizli check-in durumunu gunceller.
    public void setHizliCheckInVarMi(boolean hizliCheckInVarMi) {
        this.hizliCheckInVarMi = hizliCheckInVarMi;
    }

    // Hizli check-in bilgisiyle birlikte ucus satirini dondurur.
    @Override
    public String toString() {
        return super.toString() + " | Hizli Check-In:" + (this.hizliCheckInVarMi ? "Var" : "Yok");
    }
}
