package model;

/**
 * Temel ve ekstra agirlik ucreti hesaplanabilen bagaj turleri icin ucretlendirme arayuzu.
 */
public interface Ucretlendirilebilir {

    /**
     * Bagajin sabit temel islem ucretini hesaplar.
     *
     * @return Temel ucret (TL)
     */
    double temelUcretHesapla();

    /**
     * Ucretsiz sinir asildiginda olusan ekstra agirlik/hizmet ucretini hesaplar.
     *
     * @return Ekstra ucret (TL)
     */
    double ekstraAgirlikUcretiHesapla();

    /**
     * Temel ucret ve ekstra ucretlerin toplamini dondurur.
     *
     * @return Toplam ucret (TL)
     */
    double toplamUcretGetir();
}
