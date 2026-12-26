package servis;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import depo.MusteriDeposu;
import model.Alici;
import model.Gonderici;
import model.Kullanici;
import model.Musteri;

public class MusteriServisi {
    private final MusteriDeposu<Gonderici> gondericiDeposu;
    private final MusteriDeposu<Alici> aliciDeposu;

    public MusteriServisi(MusteriDeposu<Gonderici> gondericiDeposu, MusteriDeposu<Alici> aliciDeposu) {
        this.gondericiDeposu = Objects.requireNonNull(gondericiDeposu, "Gönderici deposu boş olamaz.");
        this.aliciDeposu = Objects.requireNonNull(aliciDeposu, "Alıcı deposu boş olamaz.");
    }

    public Gonderici gondericiEkle(Kullanici islemYapan, String ad, String telefon, String sehir, String adres) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        Gonderici gonderici = new Gonderici(ad, telefon, sehir, adres);
        yeniyseKaydet(gondericiDeposu, gonderici, "Bu telefonla kayıtlı bir gönderici zaten var.");
        return gonderici;
    }

    public Alici aliciEkle(Kullanici islemYapan, String ad, String telefon, String sehir, String adres) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        Alici alici = new Alici(ad, telefon, sehir, adres);
        yeniyseKaydet(aliciDeposu, alici, "Bu telefonla kayıtlı bir alıcı zaten var.");
        return alici;
    }

    public Optional<Gonderici> gondericiBul(Kullanici islemYapan, String telefon) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        return gondericiDeposu.bul(Musteri.telefonuSadelestir(telefon));
    }

    public Optional<Alici> aliciBul(Kullanici islemYapan, String telefon) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        return aliciDeposu.bul(Musteri.telefonuSadelestir(telefon));
    }

    public List<Gonderici> tumGondericiler(Kullanici islemYapan) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        return List.copyOf(gondericiDeposu.tumu());
    }

    public List<Alici> tumAlicilar(Kullanici islemYapan) {
        YetkiKontrolu.kargoYonetimiGerekli(islemYapan);
        return List.copyOf(aliciDeposu.tumu());
    }

    private static <T extends Musteri> void yeniyseKaydet(MusteriDeposu<T> depo, T musteri, String hataMesaji) {
        if (depo.bul(musteri.getTelefon()).isPresent()) {
            throw new IllegalArgumentException(hataMesaji);
        }
        depo.kaydet(musteri);
    }
}