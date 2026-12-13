package service;

import model.Bagaj;

/**
 * Thread sinifini kalitarak ortak transfer kuyrugundan bagajlari ucak kargo bolmesine yukleyen is parcacigi.
 */
public class KonveyorYukleyiciThread extends Thread {

    private final String bantAdi;
    private final TransferKuyrugu<Bagaj> kuyruk;
    private final HavalimaniMerkezi merkez;
    private int yuklenenSayisi;

    /**
     * Belirli bir konveyor bandi icin yukleyici thread olusturur.
     *
     * @param bantAdi Bant etiketi (or: Bant-1)
     * @param kuyruk  Ortak generic transfer kuyrugu
     * @param merkez  Singleton havalimani merkezi
     */
    public KonveyorYukleyiciThread(String bantAdi, TransferKuyrugu<Bagaj> kuyruk, HavalimaniMerkezi merkez) {
        super(bantAdi);
        this.bantAdi = bantAdi;
        this.kuyruk = kuyruk;
        this.merkez = merkez;
        this.yuklenenSayisi = 0;
    }

    @Override
    public void run() {
        while (true) {
            Bagaj siradaki = this.kuyruk.siradakiBagajiAl();
            if (siradaki == null) {
                break;
            }
            if (this.merkez.bagajiUcagaYukle(siradaki, this.bantAdi)) {
                this.yuklenenSayisi++;
            }
            try {
                Thread.sleep(35);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public int getYuklenenSayisi() {
        return this.yuklenenSayisi;
    }
}
