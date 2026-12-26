package log;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.KargoDurumu;
import model.KargoHareketi;

public class DosyaHareketLogu implements HareketLogu {
    private final Path dosya;
    private final Map<String, List<KargoHareketi>> hareketler = new HashMap<>();

    public DosyaHareketLogu(Path dosya) {
        if (dosya == null) {
            throw new IllegalArgumentException("Dosya boş olamaz.");
        }
        this.dosya = dosya;
        hareketleriYukle();
    }

    @Override
    public void ekle(String takipNo, KargoHareketi hareket) {
        if (takipNo == null || takipNo.isBlank() || hareket == null) {
            throw new IllegalArgumentException("Takip numarası ve hareket gereklidir.");
        }
        String satir = SatirDosyasi.satir(hareket.getTarihSaat().toString(), takipNo,
                hareket.getDurum().name(), hareket.getIslemYapan(), hareket.getAciklama());
        SatirDosyasi.ekle(dosya, satir);
        hareketler.computeIfAbsent(takipNo, no -> new ArrayList<>()).add(hareket);
    }

    @Override
    public List<KargoHareketi> oku(String takipNo) {
        return List.copyOf(hareketler.getOrDefault(takipNo, List.of()));
    }

    @Override
    public void sil(Set<String> takipNolari) {
        SatirDosyasi.sil(dosya, 1, takipNolari, () -> {});
        hareketler.keySet().removeAll(takipNolari);
    }

    // Her kargo için dosyayı yeniden taramak yerine hareketleri bir kez grupla.
    private void hareketleriYukle() {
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
                String[] parcalar = satir.split("\t", -1);
                if (parcalar.length != 5 || parcalar[1].isBlank()) {
                    throw new IllegalArgumentException("Hareket kaydında eksik veya fazla alan var.");
                }
                LocalDateTime tarih = LocalDateTime.parse(parcalar[0]);
                String takipNo = parcalar[1];
                KargoDurumu durum = KargoDurumu.valueOf(parcalar[2]);
                KargoHareketi hareket = new KargoHareketi(tarih, durum, parcalar[4], parcalar[3]);
                hareketler.computeIfAbsent(takipNo, no -> new ArrayList<>()).add(hareket);
            }
        } catch (DateTimeException | IllegalArgumentException hata) {
            throw new IllegalArgumentException(dosya.getFileName() + ", satır " + sira
                    + " geçersiz. Hareket kaydını kontrol edin.", hata);
        } catch (IOException hata) {
            throw new UncheckedIOException("Hareket dosyası okunamadı.", hata);
        }
    }
}
