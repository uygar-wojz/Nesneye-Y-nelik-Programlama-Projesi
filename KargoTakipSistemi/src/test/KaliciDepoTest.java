package test;

import depo.DosyaKargoDeposu;
import depo.DosyaMusteriDeposu;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import log.DosyaHareketLogu;
import model.Alici;
import model.Gonderici;
import model.KargoDurumu;
import model.KargoGorevlisi;
import servis.KargoServisi;
import servis.MusteriServisi;

public class KaliciDepoTest {
    private static final KargoGorevlisi GOREVLI = new KargoGorevlisi("Şube Görevlisi");

    public static void main(String[] args) throws IOException {
        Path klasor = Files.createTempDirectory("kalici-depo-");
        Path gonderenler = klasor.resolve("gondericiler.log");
        Path alanlar = klasor.resolve("alicilar.log");
        Path kargolar = klasor.resolve("kargolar.log");
        Path hareketler = klasor.resolve("hareketler.log");

        try {
            MusteriServisi ilk = servisKur(gonderenler, alanlar);
            ilk.gondericiEkle(GOREVLI, "Çağrı Öztürk", "0555 111 22 33", "İzmir", "Gül Sokak\nNo\t7");
            ilk.aliciEkle(GOREVLI, "Şule Ünal", "05551112233", "Elazığ", "Merkez");

            // Elle düzenlenip son satır sonu silinmiş bir dosyaya da güvenle eklenebilmeli.
            Files.writeString(gonderenler, Files.readString(gonderenler).stripTrailing());
            servisKur(gonderenler, alanlar).gondericiEkle(
                    GOREVLI, "Filiz", "05550000002", "Bursa", "Nilüfer");

            MusteriServisi ikinci = servisKur(gonderenler, alanlar);
            Gonderici gonderici = ikinci.gondericiBul(GOREVLI, "05551112233").orElseThrow();
            Alici alici = ikinci.aliciBul(GOREVLI, "0555 111 22 33").orElseThrow();
            kontrol(ikinci.tumGondericiler(GOREVLI).size() == 2, "Gönderici kayıt sayısı farklı.");
            kontrol(gonderici.getAd().equals("Çağrı Öztürk"), "Türkçe ad geri yüklenemedi.");
            kontrol(gonderici.getAdres().equals("Gül Sokak No 7"), "Adres satırı bozuldu.");
            kontrol(alici.getAd().equals("Şule Ünal"), "Aynı telefonla farklı müşteri rolleri karıştı.");

            try {
                ikinci.gondericiEkle(GOREVLI, "İkinci kayıt", "05551112233", "Bursa", "Merkez");
                throw new AssertionError("Yeniden açılışta mükerrer kayıt kabul edildi.");
            } catch (IllegalArgumentException beklenen) {
                kontrol(Files.readAllLines(gonderenler).size() == 2, "Mükerrer satır yazıldı.");
            }

            yazmaHatasiniDene(kargolar, hareketler, gonderici, alici);
        } finally {
            Files.deleteIfExists(hareketler);
            Files.deleteIfExists(kargolar);
            Files.deleteIfExists(alanlar);
            Files.deleteIfExists(gonderenler);
            Files.deleteIfExists(klasor);
        }
        System.out.println("Kalıcı depo testleri başarılı.");
    }

    private static MusteriServisi servisKur(Path gonderenler, Path alanlar) {
        return new MusteriServisi(
                new DosyaMusteriDeposu<>(gonderenler, a -> new Gonderici(a[0], a[1], a[2], a[3])),
                new DosyaMusteriDeposu<>(alanlar, a -> new Alici(a[0], a[1], a[2], a[3])));
    }

    private static void yazmaHatasiniDene(Path kargolar, Path hareketler,
            Gonderici gonderici, Alici alici) throws IOException {
        DosyaKargoDeposu depo = new DosyaKargoDeposu(kargolar, new DosyaHareketLogu(hareketler));
        KargoServisi servis = new KargoServisi(depo, () -> "KRG-12345678");

        // Aynı isimde bir klasör oluşturarak hareket dosyasına yazılmasını engelle.
        Files.createDirectory(hareketler);
        try {
            servis.kargoOlustur(GOREVLI, gonderici, alici, "Kitap");
            throw new AssertionError("Hareket yazılamadığı halde kargo kaydedildi.");
        } catch (UncheckedIOException beklenen) {
            kontrol(depo.tumu().isEmpty(), "Başarısız kayıt belleğe alındı.");
            kontrol(Files.size(kargolar) == 0, "Kargo satırı geri alınmadı.");
        }
        Files.delete(hareketler);
        String no = servis.kargoOlustur(GOREVLI, gonderici, alici, "Kitap").getTakipNo();
        servis.durumGuncelle(GOREVLI, no, KargoDurumu.YOLDA, "Araç hareket etti.");
        kontrol(Files.readAllLines(kargolar).size() == 1, "Kargo iki kez yazıldı.");
        kontrol(Files.readAllLines(hareketler).size() == 2, "Hareket sayısı hatalı.");
    }

    private static void kontrol(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}
