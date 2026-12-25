package service;

import java.time.LocalDateTime;
import model.Bagaj;

// Yalnizca service paketi icinde kullanilan konveyor hareket kaydi.
class KonveyorDurumKaydi {

    private final String takipNo;
    private final String islemYapan;
    private final String hedefBolge;
    private final LocalDateTime islemZamani;

    KonveyorDurumKaydi(String takipNo, String islemYapan, String hedefBolge) {
        this.takipNo = takipNo;
        this.islemYapan = islemYapan;
        this.hedefBolge = hedefBolge;
        this.islemZamani = LocalDateTime.now();
    }

    String getTakipNo() {
        return this.takipNo;
    }

    String getIslemYapan() {
        return this.islemYapan;
    }

    String getHedefBolge() {
        return this.hedefBolge;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s (%s)",
                this.islemZamani.format(Bagaj.TARIH_FORMATI),
                this.takipNo, this.hedefBolge, this.islemYapan);
    }
}
