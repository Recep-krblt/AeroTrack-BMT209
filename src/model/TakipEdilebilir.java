package model;

// Konveyor asamasinda konumu ve durumu takip edilebilen kayitlar icin arayuz.
public interface TakipEdilebilir {

    String DURUM_KAYIT_ALINDI = "KAYIT_ALINDI";
    String DURUM_TARAMADA = "TARAMADA";
    String DURUM_KONVEYORDE = "KONVEYORDE";
    String DURUM_YUKLENDI = "YUKLENDI";
    String DURUM_TESLIM_EDILDI = "TESLIM_EDILDI";

    String[] KONVEYOR_BOLGELERI = {
        "Check-In", "X-Ray Guvenlik", "Ayirma Bandi", "Ucak Yukleme", "Varis Teslim"
    };

    // Takip kodunu dondurur.
    String getTakipKodu();

    // Anlik konumu dondurur.
    String anlikKonumGetir();

    // Konum ve durum bilgisini gunceller.
    void durumGuncelle(String yeniKonum, String yeniDurum);

    // Tek satirlik takip ozetini dondurur.
    String takipOzetiOlustur();
}
