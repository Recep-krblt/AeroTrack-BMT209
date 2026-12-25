package service;

import java.time.LocalDateTime;
import model.Bagaj;

// Yalnizca service paketi icinde kullanilan konveyor hareket kaydi.
class KonveyorDurumKaydi {

    private final String takipNo;
    private final String islemYapan;
    private final String hedefBolge;
    private final LocalDateTime islemZamani;

    // Konveyor hareket kaydini zaman damgasiyla olusturur.
    KonveyorDurumKaydi(String takipNo, String islemYapan, String hedefBolge) {
        this.takipNo = takipNo;
        this.islemYapan = islemYapan;
        this.hedefBolge = hedefBolge;
        this.islemZamani = LocalDateTime.now();
    }

    // Islem yapilan bagajin takip numarasini dondurur.
    String getTakipNo() {
        return this.takipNo;
    }

    // Islemi yapan bant veya tarayici adini dondurur.
    String getIslemYapan() {
        return this.islemYapan;
    }

    // Bagajin yonlendirildigi hedef bolgeyi dondurur.
    String getHedefBolge() {
        return this.hedefBolge;
    }

    // Log kaydini tarih ve islem bilgisiyle metne cevirir.
    @Override
    public String toString() {
        return String.format("[%s] %s -> %s (%s)",
                this.islemZamani.format(Bagaj.TARIH_FORMATI),
                this.takipNo, this.hedefBolge, this.islemYapan);
    }
}
