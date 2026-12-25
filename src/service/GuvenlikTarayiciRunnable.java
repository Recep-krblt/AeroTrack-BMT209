package service;

import java.util.List;
import model.Bagaj;

// Bagajlari X-Ray guvenlik taramasindan geciren gorev.
public class GuvenlikTarayiciRunnable implements Runnable {

    private final String tarayiciAdi;
    private final List<Bagaj> bagajListesi;
    private final HavalimaniMerkezi merkez;
    private int tarananSayisi;

    // Tarayici adini, taranacak listeyi ve merkez referansini alir.
    public GuvenlikTarayiciRunnable(String tarayiciAdi, List<Bagaj> bagajListesi, HavalimaniMerkezi merkez) {
        this.tarayiciAdi = tarayiciAdi;
        this.bagajListesi = bagajListesi;
        this.merkez = merkez;
        this.tarananSayisi = 0;
    }

    // Listedeki bagajlari sirayla X-Ray taramasindan gecirir.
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

    // Bu gorevde taranan bagaj sayisini dondurur.
    public int getTarananSayisi() {
        return this.tarananSayisi;
    }
}
