package service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import model.Bagaj;

// Bagajlari sirali ve thread-safe tutan transfer kuyrugu.
public class TransferKuyrugu<T extends Bagaj> {

    private final LinkedList<T> kuyruk;

    // Bos kuyruk olusturur.
    public TransferKuyrugu() {
        this.kuyruk = new LinkedList<>();
    }

    // Bagaji kuyrugun sonuna ekler.
    public synchronized void ekle(T bagaj) {
        if (bagaj != null) {
            this.kuyruk.addLast(bagaj);
        }
    }

    // Kuyrugun basindaki bagaji cikarir; bossa null doner.
    public synchronized T siradakiBagajiAl() {
        if (this.kuyruk.isEmpty()) {
            return null;
        }
        return this.kuyruk.removeFirst();
    }

    // Bekleyen bagaj sayisini dondurur.
    public synchronized int boyut() {
        return this.kuyruk.size();
    }

    // Kuyruk bossa true doner.
    public synchronized boolean bosMu() {
        return this.kuyruk.isEmpty();
    }

    // Kuyruktaki tum elemanlari temizler.
    public synchronized void temizle() {
        this.kuyruk.clear();
    }

    // Verilen bagaji kuyruktan siler.
    public synchronized boolean sil(T bagaj) {
        return this.kuyruk.remove(bagaj);
    }

    // Kuyrugun kopyasini liste olarak dondurur.
    public synchronized List<T> anlikGorunumAl() {
        return new ArrayList<>(this.kuyruk);
    }
}
