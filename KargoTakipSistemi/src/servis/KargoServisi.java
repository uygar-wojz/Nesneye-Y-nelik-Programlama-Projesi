package servis;

import depo.KargoDeposu;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import model.Alici;
import model.Gonderici;
import model.Kargo;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoHareketi;
import model.Kullanici;

public class KargoServisi {
    private final KargoDeposu depo;
    private final TakipNoUretici uretici;

    public KargoServisi(KargoDeposu depo, TakipNoUretici uretici) {
        this.depo = Objects.requireNonNull(depo, "Kargo deposu boş olamaz.");
        this.uretici = Objects.requireNonNull(uretici, "Takip no üretici boş olamaz.");
    }

    public KargoBilgisi kargoOlustur(Kullanici islemYapan, Gonderici gonderici, Alici alici, String paketAciklamasi) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        String takipNo = takipNoUret();

        List<KargoHareketi> hareketler = new ArrayList<>();
        hareketler.add(new KargoHareketi(LocalDateTime.now(), KargoDurumu.KABUL_EDILDI, "Kargo kabul edildi.", islemYapan.getAd()));

        Kargo kargo = new Kargo(takipNo, gonderici, alici, paketAciklamasi, hareketler);

        depo.kaydet(kargo);
        return kargo;
    }

    public Optional<KargoBilgisi> kargoSorgula(String takipNo) {
        return kargoBul(takipNo).map(kargo -> kargo);
    }

    public List<KargoBilgisi> tumKargolar(Kullanici islemYapan) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        return List.copyOf(depo.tumu());
    }

    public int teslimEdilenleriTemizle(Kullanici islemYapan) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        return depo.teslimEdilenleriTemizle();
    }

    public void durumGuncelle(Kullanici islemYapan, String takipNo, KargoDurumu yeniDurum, String aciklama) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);

        Kargo mevcut = kargoBul(takipNo).orElseThrow(() -> new IllegalArgumentException("Kargo bulunamadı."));

        // Yazma başarısız olursa depodaki eski hareketler aynen kalsın.
        Kargo kargo = new Kargo(mevcut.getTakipNo(), mevcut.getGonderici(), mevcut.getAlici(),
                mevcut.getPaketAciklamasi(), mevcut.getHareketGecmisi());
        kargo.hareketEkle(new KargoHareketi(LocalDateTime.now(), yeniDurum, aciklama, islemYapan.getAd()));
        depo.kaydet(kargo);
    }

    private Optional<Kargo> kargoBul(String takipNo) {
        if (takipNo == null || takipNo.isBlank()) {
            throw new IllegalArgumentException("Takip numarası boş olamaz.");
        }
        return depo.bul(takipNo.strip().toUpperCase(Locale.ROOT));
    }

    private String takipNoUret() {
        String takipNo;
        do {
            takipNo = uretici.uret();
        } while (depo.bul(takipNo).isPresent());

        return takipNo;
    }
}
