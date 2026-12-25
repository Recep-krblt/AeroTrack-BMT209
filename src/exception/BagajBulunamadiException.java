package exception;

// Takip numarasi veya ucus kaydi bulunamadiginda firlatilir.
public class BagajBulunamadiException extends RuntimeException {

    // Sadece hata mesaji ile olusturur.
    public BagajBulunamadiException(String mesaj) {
        super(mesaj);
    }

    // Hata mesaji ve alttaki hata ile olusturur.
    public BagajBulunamadiException(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}
