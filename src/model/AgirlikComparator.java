package model;

import java.util.Comparator;

/**
 * Bagajlari agirliklarina gore buyukten kucuge siralayan Comparator sinifi.
 */
public class AgirlikComparator implements Comparator<Bagaj> {

    @Override
    public int compare(Bagaj b1, Bagaj b2) {
        int agirlikFarki = Double.compare(b2.getAgirlikKg(), b1.getAgirlikKg());
        if (agirlikFarki != 0) {
            return agirlikFarki;
        }
        return b1.getTakipNo().compareTo(b2.getTakipNo());
    }
}
