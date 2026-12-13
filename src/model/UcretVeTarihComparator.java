package model;

import java.util.Comparator;

/**
 * Bagajlari once toplam ucrete gore (buyukten kucuge), esitlikte kayit zamanina gore siralar.
 */
public class UcretVeTarihComparator implements Comparator<Bagaj> {

    @Override
    public int compare(Bagaj b1, Bagaj b2) {
        int ucretFarki = Double.compare(b2.toplamUcretGetir(), b1.toplamUcretGetir());
        if (ucretFarki != 0) {
            return ucretFarki;
        }
        return b1.getKayitZamani().compareTo(b2.getKayitZamani());
    }
}
