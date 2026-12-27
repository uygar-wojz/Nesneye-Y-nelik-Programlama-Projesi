package model;

import java.util.ArrayList;
import java.util.List;

public final class Kargo implements KargoBilgisi {
    private final String takipNo;
    private final Gonderici gonderici;
    private final Alici alici;
    private final String paketAciklamasi;
    private final List<KargoHareketi> hareketGecmisi;

    public Kargo(String takipNo, Gonderici gonderici, Alici alici, String paketAciklamasi,
            List<KargoHareketi> hareketGecmisi) {
        this.takipNo = Metin.takipNo(takipNo);

        if (gonderici == null) {
            throw new IllegalArgumentException("Gönderici boş olamaz.");
        }
        this.gonderici = gonderici;

        if (alici == null) {
            throw new IllegalArgumentException("Alıcı boş olamaz.");
        }
        this.alici = alici;

        this.paketAciklamasi = Metin.zorunlu(paketAciklamasi, "Paket açıklaması boş olamaz.");

        if (hareketGecmisi == null) {
            throw new IllegalArgumentException("Kargonun en az bir hareketi olmalıdır.");
        }
        this.hareketGecmisi = new ArrayList<>();
        // Dosyadan okunan geçmiş de yeni hareketlerle aynı kurallardan geçer.
        for (KargoHareketi hareket : hareketGecmisi) {
            hareketEkle(hareket);
        }
        if (this.hareketGecmisi.isEmpty()) {
            throw new IllegalArgumentException("Kargonun en az bir hareketi olmalıdır.");
        }
    }

    // Gönderici, alıcı ve hareketler sabittir. Her kargo kendi geçmiş listesine sahip olur.
    public Kargo kopya() {
        return new Kargo(takipNo, gonderici, alici, paketAciklamasi, hareketGecmisi);
    }

    private void hareketiKontrolEt(KargoHareketi yeni) {
        if (hareketGecmisi.isEmpty()) {
            if (yeni.getDurum() != KargoDurumu.KABUL_EDILDI || yeni.getTalep() != null) {
                throw new IllegalArgumentException("Kargonun ilk hareketi KABUL_EDILDI olmalıdır.");
            }
            return;
        }
        if (yeni.getTarihSaat().isBefore(sonHareket().getTarihSaat())) {
            throw new IllegalArgumentException("Yeni hareketin tarihi önceki hareketten önce olamaz.");
        }
        if (yeni.getTalep() != null) {
            if (yeni.getDurum() != getGuncelDurum() || !talepVerilebilirMi(yeni.getTalep())) {
                throw new IllegalArgumentException("Kargo “" + durumMetni() + "” durumundayken “"
                        + yeni.getTalep().getEtiket() + "” talebi verilemez.");
            }
        } else if (yeni.getDurum() != sonrakiDurum()) {
            throw new IllegalArgumentException(durumMetni() + " durumundan "
                    + yeni.getDurum().getEtiket() + " durumuna geçilemez.");
        }
    }
    @Override
    public String getTakipNo() {
        return takipNo;
    }

    @Override
    public Gonderici getGonderici() {
        return gonderici;
    }

    @Override
    public Alici getAlici() {
        return alici;
    }

    @Override
    public String getPaketAciklamasi() {
        return paketAciklamasi;
    }

    @Override
    public List<KargoHareketi> getHareketGecmisi() {
        return List.copyOf(hareketGecmisi);
    }

    @Override
    public KargoDurumu getGuncelDurum() {
        return sonHareket().getDurum();
    }

    @Override
    public KargoDurumu sonrakiDurum() {
        KargoDurumu durum = getGuncelDurum();
        return geriDonusTalebiVarMi() ? durum.geriDonusDurumu() : durum.sonrakiDurum();
    }

    // Yeni talep öncekinin yerine geçer. Durum ilerleyip talep anlamını yitirdiyse geçerli sayılmaz.
    @Override
    public KargoHareketi getAktifTalep() {
        for (int i = hareketGecmisi.size() - 1; i >= 0; i--) {
            KargoHareketi hareket = hareketGecmisi.get(i);
            if (hareket.getTalep() != null) {
                return hareket.getTalep().uygunMu(getGuncelDurum()) ? hareket : null;
            }
        }
        return null;
    }

    @Override
    public boolean talepVerilebilirMi(AliciTalebi talep) {
        return talep != null && !geriDonusTalebiVarMi() && talep.uygunMu(getGuncelDurum());
    }

    public void hareketEkle(KargoHareketi hareket) {
        if (hareket == null) {
            throw new IllegalArgumentException("Eklenecek hareket boş olamaz.");
        }
        hareketiKontrolEt(hareket);
        hareketGecmisi.add(hareket);
    }

    private KargoHareketi sonHareket() {
        return hareketGecmisi.get(hareketGecmisi.size() - 1);
    }

    @Override
    public String toString() {
        return takipNo + " - " + paketAciklamasi + " [" + getGuncelDurum() + "]";
    }
}
