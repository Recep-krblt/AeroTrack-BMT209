package service;

import java.util.List;
import model.Bagaj;

/**
 * Runnable arayuzunu uygulayarak bagajlarin guvenlik ve X-Ray taramasini es zamanli gerceklestiren gorev.
 */
public class GuvenlikTarayiciRunnable implements Runnable {

    private final String tarayiciAdi;
    private final List<Bagaj> bagajListesi;
    private final HavalimaniMerkezi merkez;
    private int tarananSayisi;

    /**
     * Guvenlik tarayici gorevi olusturur.
     *
     * @param tarayiciAdi  Tarayici birimi adi
     * @param bagajListesi Taranacak bagajlarin kopya listesi
     * @param merkez       Singleton havalimani merkezi
     */
    public GuvenlikTarayiciRunnable(String tarayiciAdi, List<Bagaj> bagajListesi, HavalimaniMerkezi merkez) {
        this.tarayiciAdi = tarayiciAdi;
        this.bagajListesi = bagajListesi;
        this.merkez = merkez;
        this.tarananSayisi = 0;
    }

    @Override
    public void run() {
        for (Bagaj bagaj : this.bagajListesi) {
            if (bagaj == null) {
                continue;
            }
            this.merkez.bagajTaramaTamamla(bagaj, this.tarayiciAdi);
            this.tarananSayisi++;
            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public int getTarananSayisi() {
        return this.tarananSayisi;
    }
}
