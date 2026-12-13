package exception;

/**
 * Bagaj veya ucus verilerinde null, bos veya aralik disi deger girildiginde firlatilan checked istisna.
 */
public class GecersizBagajVerisiException extends Exception {

    /**
     * Hata mesaji ile yeni bir GecersizBagajVerisiException olusturur.
     *
     * @param mesaj Kullaniciya gosterilecek hata aciklamasi
     */
    public GecersizBagajVerisiException(String mesaj) {
        super(mesaj);
    }

    /**
     * Hata mesaji ve kok neden ile yeni bir GecersizBagajVerisiException olusturur.
     *
     * @param mesaj Hata aciklamasi
     * @param neden Kok istisna
     */
    public GecersizBagajVerisiException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
