package test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Alici;
import model.Gonderici;
import model.Kargo;
import model.KargoDurumu;
import model.KargoHareketi;

public class KargoTest {
    private static final Gonderici GONDERICI = new Gonderici("İlayda", "05550000001", "İzmir", "Konak");
    private static final Alici ALICI = new Alici("Melisa", "05550000002", "Bursa", "Nilüfer");
    private static final LocalDateTime TARIH = LocalDateTime.of(2026, 4, 3, 9, 0);
    private static final KargoHareketi KABUL = hareket(KargoDurumu.KABUL_EDILDI);
    private static final KargoHareketi YOL = hareket(KargoDurumu.YOLDA);

    public static void main(String[] args) {
        ilkKaydiDene();
        gecisleriDene();
        kopyalariDene();
        System.out.println("Kargo doğrulama testleri başarılı.");
    }

    private static void ilkKaydiDene() {
        hataBekle("Boş takip numarası", () -> new Kargo("\u00a0", GONDERICI, ALICI, "Kitap", List.of(KABUL)));
        hataBekle("Satıra bölünen takip numarası",
                () -> new Kargo("KRG-\n001", GONDERICI, ALICI, "Kitap", List.of(KABUL)));
        hataBekle("Eksik gönderici", () -> new Kargo("KRG001", null, ALICI, "Kitap", List.of(KABUL)));
        hataBekle("Eksik alıcı", () -> new Kargo("KRG001", GONDERICI, null, "Kitap", List.of(KABUL)));
        hataBekle("Boş paket", () -> new Kargo("KRG001", GONDERICI, ALICI, "\t ", List.of(KABUL)));
        hataBekle("Eksik geçmiş", () -> kargo(null));
        hataBekle("Boş geçmiş", () -> kargo(List.of()));
        hataBekle("Geçmişte boş hareket", () -> kargo(Arrays.asList(KABUL, null)));
        hataBekle("Yolda ile başlayan geçmiş", () -> kargo(List.of(YOL)));
        hataBekle("Teslimata atlayan geçmiş", () -> kargo(List.of(KABUL, hareket(KargoDurumu.TESLIM_EDILDI))));
        hataBekle("Boş tarih", () -> new KargoHareketi(null, KargoDurumu.YOLDA, "Yolda", "Ali"));
        hataBekle("Boş durum", () -> hareket(null));
        hataBekle("Boş görevli", () -> new KargoHareketi(TARIH, KargoDurumu.YOLDA, "Yolda", " "));
        hataBekle("Boş açıklama", () -> new KargoHareketi(TARIH, KargoDurumu.YOLDA, "\u202f", "Ali"));
    }

    private static void gecisleriDene() {
        Kargo kargo = kargo(List.of(KABUL));
        hataBekle("Boş hareket", () -> kargo.hareketEkle(null));
        hataBekle("Tarihi geriye giden hareket", () -> kargo.hareketEkle(
                new KargoHareketi(TARIH.minusSeconds(1), KargoDurumu.YOLDA, "Yolda", "Ali")));

        KargoDurumu[] sira = {KargoDurumu.KABUL_EDILDI, KargoDurumu.YOLDA,
                KargoDurumu.DAGITIMDA, KargoDurumu.TESLIM_EDILDI};
        for (int i = 0; i < sira.length; i++) {
            KargoDurumu sonraki = i + 1 < sira.length ? sira[i + 1] : null;
            for (KargoDurumu aday : sira) {
                if (aday != sonraki) {
                    hataBekle(sira[i] + " -> " + aday, () -> kargo.hareketEkle(hareket(aday)));
                }
            }
            if (kargo.getGuncelDurum() != sira[i] || kargo.getHareketGecmisi().size() != i + 1) {
                throw new AssertionError("Durum veya geçmiş sırası bozuldu.");
            }
            if (sonraki != null) {
                kargo.hareketEkle(hareket(sonraki));
            }
        }
    }

    private static void kopyalariDene() {
        List<KargoHareketi> ilk = new ArrayList<>(List.of(KABUL));
        Kargo asil = kargo(ilk);
        ilk.clear();
        List<KargoHareketi> once = asil.getHareketGecmisi();
        Kargo kopya = asil.kopya();
        asil.hareketEkle(YOL);
        if (kopya.getGuncelDurum() != KargoDurumu.KABUL_EDILDI || once.size() != 1) {
            throw new AssertionError("Kopya veya daha önce okunan geçmiş değişti.");
        }
    }

    private static Kargo kargo(List<KargoHareketi> gecmis) {
        return new Kargo("KRG001", GONDERICI, ALICI, "Kitap", gecmis);
    }

    private static KargoHareketi hareket(KargoDurumu durum) {
        return new KargoHareketi(TARIH, durum, "Hareket", "Ali");
    }

    private static void hataBekle(String senaryo, Runnable islem) {
        try {
            islem.run();
        } catch (IllegalArgumentException beklenen) {
            return;
        }
        throw new AssertionError("Reddedilmesi gereken işlem kabul edildi. " + senaryo);
    }
}
