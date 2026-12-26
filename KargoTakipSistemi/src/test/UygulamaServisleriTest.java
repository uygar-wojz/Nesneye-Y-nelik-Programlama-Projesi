package test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import servis.KargoServisi;
import servis.MusteriServisi;
import servis.UygulamaServisleri;

public class UygulamaServisleriTest {
    private static final KargoGorevlisi GOREVLI = new KargoGorevlisi("Şube Görevlisi");
    private static final String TAKIP_NO = "KRG-12345678";

    public static void main(String[] args) throws IOException {
        Path klasor = Files.createTempDirectory("kargo-oturum-");
        Path kargolar = klasor.resolve("kargolar.log");
        Path hareketler = klasor.resolve("hareketler.log");
        Path gondericiler = klasor.resolve("gondericiler.log");
        Path alicilar = klasor.resolve("alicilar.log");

        try {
            // Eski sürümde iki farklı kargonun müşterileri aynı, müşteri dosyaları yok.
            String kisiler = "\tÇağrı\t05550000001\tİzmir\tKonak\tİpek\t05550000002\tAnkara\tÇankaya\t";
            Files.write(kargolar, List.of(TAKIP_NO + kisiler + "Kitap", "KRG-12345679" + kisiler + "Kalem"));
            String kabul = "\tKABUL_EDILDI\tŞube Görevlisi\tKargo kabul edildi.";
            Files.write(hareketler, List.of("2024-01-10T10:30\t" + TAKIP_NO + kabul,
                    "2024-01-10T11:00\tKRG-12345679" + kabul));

            try (UygulamaServisleri ilk = new UygulamaServisleri(klasor)) {
                ikinciOturumuDene(klasor);
                MusteriServisi musteriler = ilk.getMusteriServisi();
                kontrol(musteriler.tumGondericiler(GOREVLI).size() == 1, "Gönderici tek kez aktarılmalı.");
                kontrol(musteriler.tumAlicilar(GOREVLI).size() == 1, "Alıcı tek kez aktarılmalı.");
                kontrol(musteriler.aliciBul(GOREVLI, "05550000002").orElseThrow().getAd().equals("İpek"),
                        "Eski kargonun alıcısı geri gelmedi.");
                musteriler.gondericiEkle(GOREVLI, "Ege", "05550000003", "Bursa", "Nilüfer");
                yazmaHatasiniDene(ilk.getKargoServisi(), hareketler);
            }

            // İlk oturum kapanınca kilit kalkmalı ve aktarım yinelenmemeli.
            try (UygulamaServisleri ikinci = new UygulamaServisleri(klasor)) {
                MusteriServisi musteriler = ikinci.getMusteriServisi();
                kontrol(musteriler.gondericiBul(GOREVLI, "05550000003").orElseThrow().getAd().equals("Ege"),
                        "Henüz kargo göndermemiş müşteri kayboldu.");
                kontrol(Files.readAllLines(gondericiler).size() == 2, "Gönderici tekrar yazıldı.");
                kontrol(Files.readAllLines(alicilar).size() == 1, "Alıcı tekrar yazıldı.");
                kontrol(ikinci.getKargoServisi().tumKargolar(GOREVLI).size() == 2, "Kargo kayıtları kayboldu.");
                ikinci.getKargoServisi().durumGuncelle(GOREVLI, TAKIP_NO, KargoDurumu.YOLDA, "Araç yolda.");
                kontrol(Files.readAllLines(hareketler).size() == 3, "Yeni hareket kaydedilmedi.");
            }
        } finally {
            Files.deleteIfExists(gondericiler);
            Files.deleteIfExists(alicilar);
            Files.deleteIfExists(hareketler);
            Files.deleteIfExists(kargolar);
            Files.deleteIfExists(klasor.resolve(".oturum"));
            Files.deleteIfExists(klasor);
        }
        System.out.println("Uygulama servisleri testleri başarılı.");
    }

    private static void ikinciOturumuDene(Path klasor) {
        try {
            new UygulamaServisleri(klasor).close();
            throw new AssertionError("Aynı klasörde eş zamanlı ikinci oturum açıldı.");
        } catch (IllegalStateException beklenen) {
            kontrol(beklenen.getMessage().contains("kullanımda"), "Oturum kilidi uyarısı gelmedi.");
        }
    }

    private static void yazmaHatasiniDene(KargoServisi servis, Path hareketler) throws IOException {
        // Geçici test dosyası yerine aynı adla bir klasör açıp yazma hatası oluştur.
        String ilkIcerik = Files.readString(hareketler);
        Files.delete(hareketler);
        Files.createDirectory(hareketler);
        try {
            servis.durumGuncelle(GOREVLI, TAKIP_NO, KargoDurumu.YOLDA, "Araç yolda.");
            throw new AssertionError("Hareket yazılamadığı halde işlem tamamlandı.");
        } catch (UncheckedIOException beklenen) {
            KargoBilgisi kargo = servis.kargoSorgula(TAKIP_NO).orElseThrow();
            kontrol(kargo.getGuncelDurum() == KargoDurumu.KABUL_EDILDI, "Başarısız işlem durumu değiştirdi.");
            kontrol(kargo.getHareketGecmisi().size() == 1, "Başarısız işlem geçmişe eklendi.");
        } finally {
            Files.delete(hareketler);
            Files.writeString(hareketler, ilkIcerik);
        }
    }

    private static void kontrol(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}
