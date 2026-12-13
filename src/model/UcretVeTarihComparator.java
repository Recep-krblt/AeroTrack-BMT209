package model;

import java.util.Comparator;

/**
 * Bagajlari once toplam ucrete gore (buyukten kucuge), esitlikte kayit zamanina gore siralar.
 */
public class UcretVeTarihComparator implements Comparator<Bagaj> {

    @Override
    public int compare(Bagaj b1, Bagaj b2) {
        if (b1 == b2) {
            return 0;
        }
        if (b1 == null) {
            return 1;
        }
        if (b2 == null) {
            return -1;
        }
        int ucretFarki = Double.compare(b2.toplamUcretGetir(), b1.toplamUcretGetir());
        if (ucretFarki != 0) {
            return ucretFarki;
        }
        int zamanFarki = b1.getKayitZamani().compareTo(b2.getKayitZamani());
        if (zamanFarki != 0) {
            return zamanFarki;
        }
        return b1.getTakipNo().compareTo(b2.getTakipNo());
    }
}
