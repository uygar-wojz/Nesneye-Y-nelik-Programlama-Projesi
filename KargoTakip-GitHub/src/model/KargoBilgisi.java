package model;

import java.util.List;

public interface KargoBilgisi {
    String getTakipNo();

    Gonderici getGonderici();

    Alici getAlici();

    String getPaketAciklamasi();

    List<KargoHareketi> getHareketGecmisi();

    KargoDurumu getGuncelDurum();

    // Görevlinin uygulayabileceği bir sonraki durum. İşlemler bittiyse null döner.
    KargoDurumu sonrakiDurum();

    // Alıcının hâlâ geçerli olan son talebi. Yoksa null döner.
    KargoHareketi getAktifTalep();

    boolean talepVerilebilirMi(AliciTalebi talep);

    default boolean aktifMi() {
        return sonrakiDurum() != null;
    }

    default boolean teslimTamamlandiMi() {
        return getGuncelDurum() == KargoDurumu.TESLIM_EDILDI && !aktifMi();
    }

    default boolean geriDonusTalebiVarMi() {
        return getAktifTalep() != null && getAktifTalep().getTalep().geriDonusMu();
    }

    default boolean iadeVeyaIptalMi() {
        KargoDurumu durum = getGuncelDurum();
        return geriDonusTalebiVarMi() || durum == KargoDurumu.IADE_SURECINDE
                || durum == KargoDurumu.IADE_EDILDI || durum == KargoDurumu.IPTAL_EDILDI;
    }

    // Bekleyen iade veya iptal isteği gönderi durumunda da görünür.
    default String durumMetni() {
        return geriDonusTalebiVarMi() ? getAktifTalep().getTalep().getBeklemeMetni() : getGuncelDurum().getEtiket();
    }

    default String talepMetni() {
        KargoHareketi hareket = getAktifTalep();
        if (hareket == null) {
            return "";
        }
        AliciTalebi talep = hareket.getTalep();
        return talep.getAciklamaBasligi() == null ? talep.getEtiket()
                : talep.getEtiket() + ": " + hareket.getAciklama();
    }
}