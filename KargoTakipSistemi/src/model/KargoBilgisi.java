package model;

import java.util.List;

public interface KargoBilgisi {
    String getTakipNo();

    Gonderici getGonderici();

    Alici getAlici();

    String getPaketAciklamasi();

    List<KargoHareketi> getHareketGecmisi();

    KargoDurumu getGuncelDurum();
}