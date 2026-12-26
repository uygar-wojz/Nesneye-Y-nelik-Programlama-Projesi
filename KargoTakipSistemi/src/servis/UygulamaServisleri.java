package servis;

import depo.DosyaKargoDeposu;
import depo.DosyaMusteriDeposu;
import log.DosyaHareketLogu;
import model.Alici;
import model.Gonderici;
import model.Kargo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

// Swing ve konsol aynı dosya biçimini ve aynı servisleri kullanır.
public final class UygulamaServisleri implements AutoCloseable {

    private final FileChannel kilitDosyasi;
    private final KargoServisi kargoServisi;
    private final MusteriServisi musteriServisi;

    public UygulamaServisleri() {
        this(veriKlasoru());
    }

    public UygulamaServisleri(Path klasor) {
        kilitDosyasi = kilitle(klasor);
        try {
            DosyaHareketLogu log = new DosyaHareketLogu(klasor.resolve("hareketler.log"));
            DosyaKargoDeposu kargolar = new DosyaKargoDeposu(klasor.resolve("kargolar.log"), log);
            DosyaMusteriDeposu<Gonderici> gondericiler = new DosyaMusteriDeposu<>(
                    klasor.resolve("gondericiler.log"), a -> new Gonderici(a[0], a[1], a[2], a[3]));
            DosyaMusteriDeposu<Alici> alicilar = new DosyaMusteriDeposu<>(
                    klasor.resolve("alicilar.log"), a -> new Alici(a[0], a[1], a[2], a[3]));

            // Önceki sürümde müşteri dosyası yoktu. Mevcut kargolardaki eksik kişileri al.
            for (Kargo kargo : kargolar.tumu()) {
                Gonderici gonderici = kargo.getGonderici();
                Alici alici = kargo.getAlici();

                if (gondericiler.bul(gonderici.getTelefon()).isEmpty()) {
                    gondericiler.kaydet(gonderici);
                }
                if (alicilar.bul(alici.getTelefon()).isEmpty()) {
                    alicilar.kaydet(alici);
                }
            }

            musteriServisi = new MusteriServisi(gondericiler, alicilar);
            kargoServisi = new KargoServisi(kargolar, new RastgeleTakipNoUretici());
        } catch (RuntimeException hata) {
            close();
            throw hata;
        }
    }

    public KargoServisi getKargoServisi() {
        return kargoServisi;
    }

    public MusteriServisi getMusteriServisi() {
        return musteriServisi;
    }

    private static Path veriKlasoru() {
        try {
            Path konum = Path.of(UygulamaServisleri.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(konum) && konum.toString().endsWith(".jar")) {
                return konum.getParent().resolve("veri");
            }
            return Path.of("veri").toAbsolutePath();
        } catch (URISyntaxException hata) {
            throw new IllegalStateException("Uygulama klasörü belirlenemedi.", hata);
        }
    }

    // Aynı klasörde iki oturumun birbirinden habersiz kayıt yazmasını önler.
    private static FileChannel kilitle(Path klasor) {
        try {
            Files.createDirectories(klasor);
            FileChannel kanal = FileChannel.open(klasor.resolve(".oturum"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            try {
                if (kanal.tryLock() != null) {
                    return kanal;
                }
            } catch (OverlappingFileLockException hata) {
                // Aynı Java sürecindeki ikinci oturum da reddedilir.
            } catch (IOException hata) {
                kanal.close();
                throw hata;
            }
            kanal.close();
            throw new IllegalStateException("Bu veri klasörü kullanımda. Önce açık olan konsolu veya pencereyi kapatın.");
        } catch (IOException hata) {
            throw new UncheckedIOException("Veri klasörü açılamadı. Yazma iznini kontrol edin. " + klasor, hata);
        }
    }

    @Override
    public void close() {
        try {
            kilitDosyasi.close();
        } catch (IOException hata) {
            throw new UncheckedIOException("Oturum kapatılamadı.", hata);
        }
    }
}
