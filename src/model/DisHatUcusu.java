package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;

/**
 * Uluslararasi ucuslari temsil eden alt sinif.
 */
public class DisHatUcusu extends Ucus {

    private String gumrukKodu;

    /**
     * Varsayilan gumruk kodu ile dis hat ucusu olusturur (this() zinciri).
     */
    public DisHatUcusu(String ucusKodu, String kalkisHavalimani, String varisHavalimani,
                       LocalDateTime kalkisZamani, short ucusSuresiDk, int kapasite, char terminalKodu)
            throws GecersizBagajVerisiException {
        this(ucusKodu, kalkisHavalimani, varisHavalimani, kalkisZamani, ucusSuresiDk, kapasite, terminalKodu, "INTL-STD");
    }

    /**
     * Gumruk kodu belirterek dis hat ucusu olusturur.
     */
    public DisHatUcusu(String ucusKodu, String kalkisHavalimani, String varisHavalimani,
                       LocalDateTime kalkisZamani, short ucusSuresiDk, int kapasite,
                       char terminalKodu, String gumrukKodu) throws GecersizBagajVerisiException {
        super(ucusKodu, kalkisHavalimani, varisHavalimani, kalkisZamani, ucusSuresiDk, kapasite, terminalKodu);
        setGumrukKodu(gumrukKodu);
    }

    @Override
    public String ucusTipiGetir() {
        return "Dis Hat";
    }

    @Override
    public double bagajKatsayisiGetir() {
        return 1.35;
    }

    @Override
    public boolean pasaportKontroluGerekliMi() {
        return true;
    }

    public String getGumrukKodu() {
        return this.gumrukKodu;
    }

    public void setGumrukKodu(String gumrukKodu) throws GecersizBagajVerisiException {
        if (gumrukKodu == null || gumrukKodu.trim().isEmpty()) {
            throw new GecersizBagajVerisiException("Dis hat ucusunda gumruk kodu bos olamaz.");
        }
        this.gumrukKodu = gumrukKodu.trim().toUpperCase();
    }

    @Override
    public String toString() {
        return super.toString() + " | Pasaport:Gerekli | Gumruk:" + this.gumrukKodu;
    }
}
