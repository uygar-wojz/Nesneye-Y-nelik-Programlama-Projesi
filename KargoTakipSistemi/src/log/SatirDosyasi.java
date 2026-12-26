package log;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;

public final class SatirDosyasi {
    private SatirDosyasi() {
    }

    public static String satir(String... alanlar) {
        StringJoiner sonuc = new StringJoiner("\t");
        for (String alan : alanlar) {
            sonuc.add(alan.replaceAll("[\r\n\t]+", " "));
        }
        return sonuc.toString();
    }

    public static void ekle(Path dosya, String satir) {
        ekle(dosya, satir, () -> {});
    }

    public static void sil(Path dosya, int takipAlani, Set<String> takipNolari, Runnable ilgiliKayitlariSil) {
        try {
            String eski = Files.readString(dosya, StandardCharsets.UTF_8);
            StringBuilder kalan = new StringBuilder();
            Set<String> bulunanlar = new HashSet<>();
            // Satır sonlarını koru. Takip numarası açıklamada da geçebilir.
            for (String satir : eski.split("(?<=\n)|(?<=\r)(?!\n)")) {
                String[] alanlar = satir.split("\t", takipAlani + 2);
                if (alanlar.length > takipAlani + 1 && takipNolari.contains(alanlar[takipAlani])) {
                    bulunanlar.add(alanlar[takipAlani]);
                } else {
                    kalan.append(satir);
                }
            }
            if (!bulunanlar.equals(takipNolari)) {
                throw new IllegalStateException(dosya.getFileName() + " değişmiş. Uygulamayı yeniden açın.");
            }

            degistir(dosya, kalan);
            try {
                ilgiliKayitlariSil.run();
            } catch (RuntimeException hata) {
                // Hareketler silinemediyse kargo dosyasını eski haline getir.
                degistir(dosya, eski);
                throw hata;
            }
        } catch (IOException hata) {
            throw new UncheckedIOException(dosya.getFileName() + " güncellenemedi.", hata);
        }
    }

    private static void degistir(Path dosya, CharSequence icerik) throws IOException {
        Path gecici = Files.createTempFile(dosya.toAbsolutePath().getParent(), "kargo-", ".tmp");
        try {
            Files.writeString(gecici, icerik, StandardCharsets.UTF_8);
            Files.move(gecici, dosya, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException hata) {
            Files.deleteIfExists(gecici);
            throw hata;
        }
    }

    // İlgili kayıt da yazılana kadar ilk dosyanın eski boyutunu sakla.
    public static void ekle(Path dosya, String satir, Runnable ilgiliKaydiYaz) {
        try {
            Files.createDirectories(dosya.toAbsolutePath().getParent());
            try (RandomAccessFile hedef = new RandomAccessFile(dosya.toFile(), "rw")) {
                long eskiBoyut = hedef.length();
                String satirSonu = System.lineSeparator();
                if (eskiBoyut > 0) {
                    hedef.seek(eskiBoyut - 1);
                    int son = hedef.read();
                    if (son != '\n' && son != '\r') {
                        satir = satirSonu + satir;
                    }
                }
                try {
                    hedef.write((satir + satirSonu).getBytes(StandardCharsets.UTF_8));
                    ilgiliKaydiYaz.run();
                } catch (IOException | RuntimeException hata) {
                    hedef.setLength(eskiBoyut);
                    throw hata;
                }
            }
        } catch (IOException hata) {
            throw new UncheckedIOException(dosya.getFileName() + " dosyasına yazılamadı.", hata);
        }
    }
}
