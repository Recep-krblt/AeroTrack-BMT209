package model;

import java.util.Comparator;

// Bagajlari once ucrete (azalan), esitlikte kayit zamanina gore siralar.
public class UcretVeTarihComparator implements Comparator<Bagaj> {

    // Iki bagaji ucrete gore azalan, esitlikte kayit zamani ve takip nosuna gore siralar.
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
