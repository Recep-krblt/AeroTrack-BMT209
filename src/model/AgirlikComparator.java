package model;

import java.util.Comparator;

// Bagajlari agirliklarina gore azalan siralar.
public class AgirlikComparator implements Comparator<Bagaj> {

    // Iki bagaji agirliga gore buyukten kucuge, esitlikte takip nosuna gore siralar.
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
        int agirlikFarki = Double.compare(b2.getAgirlikKg(), b1.getAgirlikKg());
        if (agirlikFarki != 0) {
            return agirlikFarki;
        }
        return b1.getTakipNo().compareTo(b2.getTakipNo());
    }
}
