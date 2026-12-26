package depo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import log.SatirDosyasi;
import model.Musteri;

public class DosyaMusteriDeposu<T extends Musteri> implements MusteriDeposu<T> {
    private final Path dosya;
    private final Map<String, T> kayitlar = new LinkedHashMap<>();

    public DosyaMusteriDeposu(Path dosya, Function<String[], T> olusturucu) {
        if (dosya == null || olusturucu == null) {
            throw new IllegalArgumentException("Müşteri dosyası ve oluşturucu gereklidir.");
        }
        this.dosya = dosya;
        kayitlariYukle(olusturucu);
    }

    @Override
    public void kaydet(T musteri) {
        if (musteri == null) {
            throw new IllegalArgumentException("Kaydedilecek müşteri boş olamaz.");
        }
        if (kayitlar.containsKey(musteri.getTelefon())) {
            throw new IllegalArgumentException("Bu telefonla kayıtlı bir müşteri zaten var.");
        }
        String satir = SatirDosyasi.satir(musteri.getAd(), musteri.getTelefon(),
                musteri.getSehir(), musteri.getAdres());
        SatirDosyasi.ekle(dosya, satir);
        kayitlar.put(musteri.getTelefon(), musteri);
    }

    @Override
    public Optional<T> bul(String telefon) {
        return Optional.ofNullable(kayitlar.get(Musteri.telefonuSadelestir(telefon)));
    }

    @Override
    public List<T> tumu() {
        return new ArrayList<>(kayitlar.values());
    }

    private void kayitlariYukle(Function<String[], T> olusturucu) {
        if (Files.notExists(dosya)) {
            return;
        }
        int sira = 0;
        try {
            for (String satir : Files.readAllLines(dosya, StandardCharsets.UTF_8)) {
                sira++;
                if (satir.isBlank()) {
                    continue;
                }
                String[] alanlar = satir.split("\t", -1);
                if (alanlar.length != 4) {
                    throw new IllegalArgumentException("Dört müşteri alanı gerekli.");
                }
                T musteri = olusturucu.apply(alanlar);
                if (kayitlar.putIfAbsent(musteri.getTelefon(), musteri) != null) {
                    throw new IllegalArgumentException("Aynı telefon birden fazla kayıtlı.");
                }
            }
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException(dosya.getFileName() + ", satır " + sira + ". "
                    + hata.getMessage(), hata);
        } catch (IOException hata) {
            throw new UncheckedIOException(dosya.getFileName() + " dosyası okunamadı.", hata);
        }
    }
}
