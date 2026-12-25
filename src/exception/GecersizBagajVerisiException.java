package exception;

// Bos, null veya gecersiz aralikta bagaj/ucus verisi girildiginde firlatilir.
public class GecersizBagajVerisiException extends Exception {

    // Sadece hata mesaji ile olusturur.
    public GecersizBagajVerisiException(String mesaj) {
        super(mesaj);
    }

    // Hata mesaji ve alttaki hata ile olusturur.
    public GecersizBagajVerisiException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
