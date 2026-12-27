package log;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import java.util.zip.CRC32;
import model.Metin;

public final class SatirDosyasi {
    private final Path dosya;
    private final CRC32 ozet = new CRC32();
    private long boyut;
    private FileTime sonYazma;

    public SatirDosyasi(Path dosya) {
        this.dosya = dosya;
    }

    public String dosyaAdi() {
        return dosya.getFileName().toString();
    }

    public List<String> oku() throws IOException {
        if (Files.notExists(dosya)) {
            return List.of();
        }
        String icerik = Files.readString(dosya, StandardCharsets.UTF_8);
        guncelle(icerik);
        // Bazı Windows metin düzenleyicileri ilk satıra UTF-8 imzası koyar.
        if (icerik.startsWith("\uFEFF")) {
            icerik = icerik.substring(1);
        }
        return icerik.lines().collect(Collectors.toList());
    }

    private void guncelle(String icerik) {
        byte[] veri = icerik.getBytes(StandardCharsets.UTF_8);
        boyut = veri.length;
        ozet.reset();
        ozet.update(veri);
        zamaniOku();
    }

    private void zamaniOku() {
        try {
            sonYazma = Files.getLastModifiedTime(dosya);
        } catch (IOException hata) {
            // Kayıt tamamlandı. Sonraki işlemde içeriğin tamamını karşılaştır.
            sonYazma = null;
        }
    }

    // Oturum sırasında silinmiş bir dosyayı boş sanıp üstüne kayıt ekleme.
    public void kontrolEt() {
        try {
            if (boyut == 0 && Files.notExists(dosya)) {
                return;
            }
            if (!Files.isRegularFile(dosya) || Files.size(dosya) != boyut) {
                throw new IOException("Dosya bulunamadı veya boyutu değişti.");
            }
            FileTime simdi = Files.getLastModifiedTime(dosya);
            if (!simdi.equals(sonYazma)) {
                CRC32 yeni = new CRC32();
                yeni.update(Files.readAllBytes(dosya));
                if (yeni.getValue() != ozet.getValue()) {
                    throw new IOException("Dosya içeriği değişti.");
                }
                sonYazma = simdi;
            }
        } catch (IOException hata) {
            throw new UncheckedIOException(dosya.getFileName()
                    + " değişmiş veya erişilemiyor. Dosyayı kontrol edip uygulamayı yeniden açın.", hata);
        }
    }

    public static String satir(String... alanlar) {
        StringJoiner sonuc = new StringJoiner("\t");
        for (String alan : alanlar) {
            sonuc.add(alan.replaceAll("[\r\n\t]+", " "));
        }
        return sonuc.toString();
    }

    public void ekle(String satir) {
        ekle(satir, () -> {});
    }

    public void sil(int takipAlani, Set<String> takipNolari, Runnable ilgiliKayitlariSil) {
        kontrolEt();
        try {
            String eski = Files.readString(dosya, StandardCharsets.UTF_8);
            StringBuilder kalan = new StringBuilder();
            String veri = eski;
            if (eski.startsWith("\uFEFF")) {
                kalan.append('\uFEFF');
                veri = eski.substring(1);
            }
            Set<String> bulunanlar = new HashSet<>();
            // Satır sonlarını koru. Takip numarası açıklamada da geçebilir.
            for (String satir : veri.split("(?<=\n)|(?<=\r)(?!\n)")) {
                String[] alanlar = satir.split("\t", takipAlani + 2);
                String numara = alanlar.length > takipAlani + 1 ? Metin.tekSatir(alanlar[takipAlani]) : "";
                if (takipNolari.contains(numara)) {
                    bulunanlar.add(numara);
                } else {
                    kalan.append(satir);
                }
            }
            if (!bulunanlar.equals(takipNolari)) {
                throw new IllegalStateException(dosya.getFileName() + " değişmiş. Uygulamayı yeniden açın.");
            }

            String yeni = kalan.toString();
            degistir(dosya, yeni);
            try {
                ilgiliKayitlariSil.run();
            } catch (RuntimeException hata) {
                // Hareketler silinemediyse kargo dosyasını eski haline getir.
                degistir(dosya, eski);
                throw hata;
            }
            guncelle(yeni);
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
    public void ekle(String satir, Runnable ilgiliKaydiYaz) {
        kontrolEt();
        try {
            Files.createDirectories(dosya.toAbsolutePath().getParent());
            try (RandomAccessFile hedef = new RandomAccessFile(dosya.toFile(), "rw")) {
                long eskiBoyut = hedef.length();
                if (eskiBoyut != boyut) {
                    throw new IOException("Dosya boyutu değişti.");
                }
                String satirSonu = System.lineSeparator();
                if (eskiBoyut > 0) {
                    hedef.seek(eskiBoyut - 1);
                    int son = hedef.read();
                    if (son != '\n' && son != '\r') {
                        satir = satirSonu + satir;
                    }
                }
                byte[] veri = (satir + satirSonu).getBytes(StandardCharsets.UTF_8);
                try {
                    hedef.write(veri);
                    ilgiliKaydiYaz.run();
                } catch (IOException | RuntimeException hata) {
                    hedef.setLength(eskiBoyut);
                    throw hata;
                }
                boyut += veri.length;
                ozet.update(veri);
            }
            zamaniOku();
        } catch (IOException hata) {
            throw new UncheckedIOException(dosya.getFileName() + " dosyasına yazılamadı.", hata);
        }
    }
}
