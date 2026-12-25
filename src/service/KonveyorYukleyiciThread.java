package service;

import model.Bagaj;

// Ortak kuyruktan bagaj cekip ucus kargo bolmesine yukleyen is parcacigi.
public class KonveyorYukleyiciThread extends Thread {

    private final String bantAdi;
    private final TransferKuyrugu<Bagaj> kuyruk;
    private final HavalimaniMerkezi merkez;
    private int yuklenenSayisi;

    // Bant adi, ortak kuyruk ve merkez nesnesiyle thread olusturur.
    public KonveyorYukleyiciThread(String bantAdi, TransferKuyrugu<Bagaj> kuyruk, HavalimaniMerkezi merkez) {
        super(bantAdi);
        this.bantAdi = bantAdi;
        this.kuyruk = kuyruk;
        this.merkez = merkez;
        this.yuklenenSayisi = 0;
    }

    // Kuyruk bosalana kadar bagaj alip ucusa yukler.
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

    // Bu bandin yukledigi bagaj sayisini dondurur.
    public int getYuklenenSayisi() {
        return this.yuklenenSayisi;
    }
}
