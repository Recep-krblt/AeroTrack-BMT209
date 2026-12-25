package model;

import exception.GecersizBagajVerisiException;
import java.time.LocalDateTime;
import java.util.Locale;

// Yurt disi ucus sinifi.
public class DisHatUcusu extends Ucus {

    private String gumrukKodu;

    // Varsayilan gumruk kodu ile dis hat ucusu olusturur.
    public DisHatUcusu(String ucusKodu, String kalkisHavalimani, String varisHavalimani,
                       LocalDateTime kalkisZamani, short ucusSuresiDk, int kapasite, char terminalKodu)
            throws GecersizBagajVerisiException {
        this(ucusKodu, kalkisHavalimani, varisHavalimani, kalkisZamani, ucusSuresiDk, kapasite, terminalKodu, "INTL-STD");
    }

    // Gumruk kodu belirterek dis hat ucusu olusturur.
    public DisHatUcusu(String ucusKodu, String kalkisHavalimani, String varisHavalimani,
                       LocalDateTime kalkisZamani, short ucusSuresiDk, int kapasite,
                       char terminalKodu, String gumrukKodu) throws GecersizBagajVerisiException {
        super(ucusKodu, kalkisHavalimani, varisHavalimani, kalkisZamani, ucusSuresiDk, kapasite, terminalKodu);
        setGumrukKodu(gumrukKodu);
    }

    // Ucus tipini "Dis Hat" olarak dondurur.
    @Override
    public String ucusTipiGetir() {
        return "Dis Hat";
    }

    // Dis hat bagaj katsayisini dondurur.
    @Override
    public double bagajKatsayisiGetir() {
        return 1.35;
    }

    // Dis hat ucuslarda pasaport kontrolu gerektigini bildirir.
    @Override
    public boolean pasaportKontroluGerekliMi() {
        return true;
    }

    // Gumruk kodunu dondurur.
    public String getGumrukKodu() {
        return this.gumrukKodu;
    }

    // Gumruk kodunu dogrulayip buyuk harfle atar.
    public void setGumrukKodu(String gumrukKodu) throws GecersizBagajVerisiException {
        Bagaj.metinGuvenligiDogrula(gumrukKodu, "Gumruk kodu");
        this.gumrukKodu = gumrukKodu.trim().toUpperCase(Locale.ROOT);
    }

    // Dis hat bilgisiyle birlikte ucus satirini dondurur.
    @Override
    public String toString() {
        return super.toString() + " | Pasaport:Gerekli | Gumruk:" + this.gumrukKodu;
    }
}
