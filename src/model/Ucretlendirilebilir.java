package model;

// Bagaj ucret hesabi icin ortak metotlari tanimlayan arayuz.
public interface Ucretlendirilebilir {

    // Sabit temel islem ucretini dondurur (TL).
    double temelUcretHesapla();

    // Sinir asimi ve ek hizmet ucretlerini hesaplar (TL).
    double ekstraAgirlikUcretiHesapla();

    // Temel ve ekstra ucret toplamini dondurur (TL).
    double toplamUcretGetir();
}
