package model;

/**
 * Konveyor ve transfer surecinde konumu/durumu izlenebilen varliklar icin sozlesme.
 */
public interface TakipEdilebilir {

    String DURUM_KAYIT_ALINDI = "KAYIT_ALINDI";
    String DURUM_TARAMADA = "TARAMADA";
    String DURUM_KONVEYORDE = "KONVEYORDE";
    String DURUM_YUKLENDI = "YUKLENDI";
    String DURUM_TESLIM_EDILDI = "TESLIM_EDILDI";

    String[] KONVEYOR_BOLGELERI = {
        "Check-In", "X-Ray Guvenlik", "Ayirma Bandi", "Ucak Yukleme", "Varis Teslim"
    };

    /**
     * Varligin benzersiz takip kodunu dondurur.
     *
     * @return Takip kodu
     */
    String getTakipKodu();

    /**
     * Varligin havalimani icindeki guncel konumunu dondurur.
     *
     * @return Anlik konum bilgisi
     */
    String anlikKonumGetir();

    /**
     * Varligin konum ve durum bilgisini gunceller.
     *
     * @param yeniKonum Yeni fiziksel konum
     * @param yeniDurum Yeni durum sabiti
     */
    void durumGuncelle(String yeniKonum, String yeniDurum);

    /**
     * Kullaniciya gosterilecek tek satirlik takip ozetini olusturur.
     *
     * @return Takip ozet metni
     */
    String takipOzetiOlustur();
}
