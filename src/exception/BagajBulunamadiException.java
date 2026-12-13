package exception;

/**
 * Takip numarasi veya ucus kaydi sistemde bulunamadiginda firlatilan unchecked istisna.
 */
public class BagajBulunamadiException extends RuntimeException {

    /**
     * Hata mesaji ile yeni bir BagajBulunamadiException olusturur.
     *
     * @param mesaj Bulunamayan kayit hakkindaki aciklama
     */
    public BagajBulunamadiException(String mesaj) {
        super(mesaj);
    }

    /**
     * Hata mesaji ve kok neden ile yeni bir BagajBulunamadiException olusturur.
     *
     * @param mesaj Hata aciklamasi
     * @param neden Kok istisna
     */
    public BagajBulunamadiException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
