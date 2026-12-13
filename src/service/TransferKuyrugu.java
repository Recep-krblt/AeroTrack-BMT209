package service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import model.Bagaj;

/**
 * Sinirli tur parametresi (<T extends Bagaj>) kullanan thread-safe generic transfer kuyrugu.
 *
 * @param <T> Bagaj veya alt siniflarindan biri
 */
public class TransferKuyrugu<T extends Bagaj> {

    private final LinkedList<T> kuyruk;

    /**
     * Bos bir transfer kuyrugu olusturur.
     */
    public TransferKuyrugu() {
        this.kuyruk = new LinkedList<>();
    }

    /**
     * Kuyrugun sonuna yeni bir bagaj ekler (synchronized).
     *
     * @param bagaj Eklenecek bagaj
     */
    public synchronized void ekle(T bagaj) {
        if (bagaj != null) {
            this.kuyruk.addLast(bagaj);
        }
    }

    /**
     * Kuyrugun basindaki bagaji cikarip dondurur; kuyruk bossa null doner (synchronized).
     *
     * @return Siradaki bagaj veya null
     */
    public synchronized T siradakiBagajiAl() {
        if (this.kuyruk.isEmpty()) {
            return null;
        }
        return this.kuyruk.removeFirst();
    }

    /**
     * Kuyruktaki mevcut eleman sayisini dondurur.
     *
     * @return Eleman sayisi
     */
    public synchronized int boyut() {
        return this.kuyruk.size();
    }

    /**
     * Kuyrugun bos olup olmadigini kontrol eder.
     *
     * @return Bossa true
     */
    public synchronized boolean bosMu() {
        return this.kuyruk.isEmpty();
    }

    /**
     * Kuyrugu temizler.
     */
    public synchronized void temizle() {
        this.kuyruk.clear();
    }

    /**
     * Belirtilen bagaji kuyruktan siler (synchronized).
     *
     * @param bagaj Silinecek bagaj
     * @return Kuyrukta bulunup silindiyse true
     */
    public synchronized boolean sil(T bagaj) {
        return this.kuyruk.remove(bagaj);
    }

    /**
     * Kuyrugun anlik kopyasini liste olarak dondurur.
     *
     * @return Kuyruk elemanlarinin kopyasi
     */
    public synchronized List<T> anlikGorunumAl() {
        return new ArrayList<>(this.kuyruk);
    }
}
