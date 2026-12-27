package log;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import model.AliciTalebi;
import model.KargoDurumu;
import model.KargoHareketi;
import model.Metin;

public class DosyaHareketLogu implements HareketLogu {
    private final SatirDosyasi dosya;
    private final Map<String, List<KargoHareketi>> hareketler = new HashMap<>();

    public DosyaHareketLogu(Path dosya) {
        if (dosya == null) {
            throw new IllegalArgumentException("Dosya boş olamaz.");
        }
        this.dosya = new SatirDosyasi(dosya);
        hareketleriYukle();
    }

    @Override
    public void ekle(String takipNo, KargoHareketi hareket) {
        if (takipNo == null || takipNo.isBlank() || hareket == null) {
            throw new IllegalArgumentException("Takip numarası ve hareket gereklidir.");
        }
        topluEkle(takipNo, List.of(hareket));
    }

    @Override
    public void topluEkle(String takipNo, List<KargoHareketi> yeni) {
        takipNo = Metin.takipNo(takipNo);
        if (yeni.isEmpty()) {
            return;
        }
        // Bütün hareketler aynı yazma işlemine girer. Bir hata olursa yarım kayıt kalmaz.
        StringJoiner satirlar = new StringJoiner(System.lineSeparator());
        for (KargoHareketi hareket : yeni) {
            String satir = SatirDosyasi.satir(hareket.getTarihSaat().toString(), takipNo,
                    hareket.getDurum().name(), hareket.getIslemYapan(), hareket.getAciklama());
            // Altıncı alan yalnız alıcı taleplerinde bulunur. Eski kayıtlar beş alanlı kalır.
            satirlar.add(hareket.getTalep() == null ? satir : satir + "\t" + hareket.getTalep().name());
        }
        dosya.ekle(satirlar.toString());
        hareketler.computeIfAbsent(takipNo, no -> new ArrayList<>()).addAll(yeni);
    }

    @Override
    public void kayitlariDogrula(Set<String> takipNolari) {
        if (!takipNolari.containsAll(hareketler.keySet())) {
            throw new IllegalArgumentException(dosya.dosyaAdi()
                    + " içinde kargosu bulunamayan hareket var. Kargo ve hareket dosyalarını birlikte kontrol edin.");
        }
    }

    @Override
    public List<KargoHareketi> oku(String takipNo) {
        return List.copyOf(hareketler.getOrDefault(takipNo, List.of()));
    }

    @Override
    public void sil(Set<String> takipNolari) {
        dosya.sil(1, takipNolari, () -> {});
        hareketler.keySet().removeAll(takipNolari);
    }

    // Her kargo için dosyayı yeniden taramak yerine hareketleri bir kez grupla.
    private void hareketleriYukle() {
        int sira = 0;
        try {
            for (String satir : dosya.oku()) {
                sira++;
                if (satir.isBlank()) {
                    continue;
                }
                String[] parcalar = satir.split("\t", -1);
                if (parcalar.length < 5 || parcalar.length > 6 || parcalar[1].isBlank()) {
                    throw new IllegalArgumentException("Hareket kaydında eksik veya fazla alan var.");
                }
                LocalDateTime tarih = LocalDateTime.parse(parcalar[0]);
                String takipNo = Metin.takipNo(parcalar[1]);
                KargoDurumu durum = KargoDurumu.valueOf(parcalar[2]);
                AliciTalebi talep = parcalar.length == 6 ? AliciTalebi.valueOf(parcalar[5]) : null;
                KargoHareketi hareket = new KargoHareketi(tarih, durum, parcalar[4], parcalar[3], talep);
                hareketler.computeIfAbsent(takipNo, no -> new ArrayList<>()).add(hareket);
            }
        } catch (DateTimeException | IllegalArgumentException hata) {
            throw new IllegalArgumentException(dosya.dosyaAdi() + ", satır " + sira
                    + " geçersiz. Hareket kaydını kontrol edin.", hata);
        } catch (IOException hata) {
            throw new UncheckedIOException("Hareket dosyası okunamadı.", hata);
        }
    }
}
