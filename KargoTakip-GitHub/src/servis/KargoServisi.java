package servis;

import depo.KargoDeposu;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import model.Alici;
import model.AliciTalebi;
import model.Gonderici;
import model.Kargo;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoHareketi;
import model.Kullanici;
import model.Metin;

public class KargoServisi {
    private static final int TAKIP_NO_DENEME_SINIRI = 100;
    private final KargoDeposu depo;
    private final TakipNoUretici uretici;

    public KargoServisi(KargoDeposu depo, TakipNoUretici uretici) {
        this.depo = Objects.requireNonNull(depo, "Kargo deposu boş olamaz.");
        this.uretici = Objects.requireNonNull(uretici, "Takip no üretici boş olamaz.");
    }

    public KargoBilgisi kargoOlustur(Kullanici islemYapan, Gonderici gonderici, Alici alici,
            String paketAciklamasi) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        String takipNo = takipNoUret();

        KargoHareketi kabul = new KargoHareketi(LocalDateTime.now(), KargoDurumu.KABUL_EDILDI,
                "Kargo kabul edildi.", islemYapan.getAd());
        Kargo kargo = new Kargo(takipNo, gonderici, alici, paketAciklamasi, List.of(kabul));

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

        // Depo bir kopya verir. Değişiklik ancak kaydet başarılı olunca geçerlidir.
        Kargo kargo = kargoBul(takipNo).orElseThrow(() -> new IllegalArgumentException("Kargo bulunamadı."));
        kargo.hareketEkle(new KargoHareketi(LocalDateTime.now(), yeniDurum, aciklama, islemYapan.getAd()));
        depo.kaydet(kargo);
    }

    // Alıcı durumu değiştirmez. İsteği geçmişe yazılır, uygulamak görevlinin işidir.
    public KargoBilgisi talepOlustur(String takipNo, String telefonSonDort, AliciTalebi talep, String aciklama) {
        if (talep == null) {
            throw new IllegalArgumentException("Talep seçin.");
        }
        Kargo kargo = kargoBul(takipNo).orElseThrow(() -> new IllegalArgumentException("Kargo bulunamadı."));
        YetkiKontrolu.aliciGerekli(kargo.getAlici(), telefonSonDort);

        String baslik = talep.getAciklamaBasligi();
        String not = baslik == null ? talep.getBilgi() : Metin.zorunlu(aciklama, baslik + " alanını doldurun.");
        kargo.hareketEkle(new KargoHareketi(LocalDateTime.now(), kargo.getGuncelDurum(), not,
                kargo.getAlici().getAd(), talep));
        depo.kaydet(kargo);
        return kargo;
    }

    private Optional<Kargo> kargoBul(String takipNo) {
        return depo.bul(Metin.takipNo(takipNo).toUpperCase(Locale.ROOT));
    }

    private String takipNoUret() {
        // Hatalı bir üretici hep aynı numarayı döndürürse ekran kilitlenmesin.
        for (int deneme = 0; deneme < TAKIP_NO_DENEME_SINIRI; deneme++) {
            String takipNo = Metin.takipNo(uretici.uret()).toUpperCase(Locale.ROOT);
            if (depo.bul(takipNo).isEmpty()) {
                return takipNo;
            }
        }
        throw new IllegalStateException("Benzersiz takip numarası üretilemedi. Lütfen tekrar deneyin.");
    }
}
