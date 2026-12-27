package test;

import depo.BellekKargoDeposu;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import model.Alici;
import model.Gonderici;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import model.Kullanici;
import servis.KargoServisi;
import servis.MusteriServisi;
import servis.RastgeleTakipNoUretici;
import servis.UygulamaServisleri;

public class TeslimGecmisiTest {
    private static final KargoGorevlisi GOREVLI = new KargoGorevlisi("Şube Görevlisi");

    public static void main(String[] args) throws IOException {
        bellegiDene();
        dosyalariDene();
        System.out.println("Teslim geçmişi testleri başarılı.");
    }

    private static void bellegiDene() {
        KargoServisi servis = new KargoServisi(new BellekKargoDeposu(), new RastgeleTakipNoUretici());
        Gonderici gonderici = new Gonderici("Ege", "05550000001", "İzmir", "Konak");
        Alici alici = new Alici("Can", "05550000002", "Ankara", "Çankaya");
        String teslim = teslimEt(servis, gonderici, alici);
        String yeni = servis.kargoOlustur(GOREVLI, gonderici, alici, "Defter").getTakipNo();
        for (Kullanici kisi : new Kullanici[] {gonderici, null}) {
            try {
                servis.teslimEdilenleriTemizle(kisi);
                throw new AssertionError("Yetkisiz temizleme kabul edildi.");
            } catch (IllegalArgumentException beklenen) {
                kontrol(servis.kargoSorgula(teslim).isPresent(), "Yetkisiz işlem geçmişi sildi.");
            }
        }
        kontrol(servis.teslimEdilenleriTemizle(GOREVLI) == 1, "Bellekte silinen kayıt sayısı yanlış.");
        kontrol(servis.kargoSorgula(teslim).isEmpty(), "Teslim edilen kargo bellekte kaldı.");
        kontrol(servis.kargoSorgula(yeni).isPresent(), "Yeni kabul edilen kargo silindi.");
    }

    private static void dosyalariDene() throws IOException {
        Path klasor = Files.createTempDirectory("teslim-gecmisi-");
        Path kargolar = klasor.resolve("kargolar.log");
        Path hareketler = klasor.resolve("hareketler.log");
        Path gondericiler = klasor.resolve("gondericiler.log");
        Path alicilar = klasor.resolve("alicilar.log");
        try {
            String aktif;
            try (UygulamaServisleri ilk = new UygulamaServisleri(klasor)) {
                MusteriServisi musteriler = ilk.getMusteriServisi();
                KargoServisi servis = ilk.getKargoServisi();
                Gonderici ortak = musteriler.gondericiEkle(GOREVLI, "Ege", "05550000001", "İzmir", "Konak");
                Alici alici = musteriler.aliciEkle(GOREVLI, "Can", "05550000002", "Ankara", "Çankaya");
                Alici diger = musteriler.aliciEkle(GOREVLI, "Ada", "05550000003", "Bursa", "Nilüfer");
                String onceki = teslimEt(servis, ortak, alici);
                // Açıklamada geçen takip numarası, aktif kargonun silinmesine yol açmamalı.
                aktif = servis.kargoOlustur(GOREVLI, ortak, alici, "Ek paket " + onceki).getTakipNo();
                servis.durumGuncelle(GOREVLI, aktif, KargoDurumu.YOLDA, "Önceki paket " + onceki);
                String son = teslimEt(servis, ortak, diger);
                String gonderenler = Files.readString(gondericiler);
                String alanlar = Files.readString(alicilar);

                dosyaHatasiniDene(servis, kargolar, hareketler);
                kontrol(servis.teslimEdilenleriTemizle(GOREVLI) == 2, "İki teslimat silinmeliydi.");
                kontrol(servis.kargoSorgula(onceki).isEmpty() && servis.kargoSorgula(son).isEmpty(),
                        "Silinen kargo sorgulanabiliyor.");
                kontrol(servis.teslimEdilenleriTemizle(GOREVLI) == 0, "İkinci temizlikte kayıt silindi.");
                kontrol(Files.readAllLines(kargolar).size() == 1, "Kargo dosyasında yanlış sayıda kayıt var.");
                kontrol(Files.readAllLines(hareketler).size() == 2, "Yalnız aktif hareketler kalmalı.");
                kontrol(Files.readString(gondericiler).equals(gonderenler)
                        && Files.readString(alicilar).equals(alanlar), "Müşteri dosyaları değişti.");
            }
            try (UygulamaServisleri ikinci = new UygulamaServisleri(klasor)) {
                KargoServisi servis = ikinci.getKargoServisi();
                kontrol(servis.tumKargolar(GOREVLI).size() == 1, "Silinen kayıtlar geri geldi.");
                KargoBilgisi kalan = servis.kargoSorgula(aktif).orElseThrow();
                kontrol(kalan.getGuncelDurum() == KargoDurumu.YOLDA && kalan.getHareketGecmisi().size() == 2,
                        "Aktif kargonun geçmişi bozuldu.");
                kontrol(ikinci.getMusteriServisi().aliciBul(GOREVLI, "05550000003").isPresent(),
                        "Sadece teslim edilmiş kargosu olan alıcı kayboldu.");
                servis.durumGuncelle(GOREVLI, aktif, KargoDurumu.DAGITIMDA, "Dağıtıma çıktı.");
                kontrol(servis.teslimEdilenleriTemizle(GOREVLI) == 0, "Dağıtımdaki kargo silindi.");
            }
        } finally {
            Files.deleteIfExists(hareketler);
            Files.deleteIfExists(kargolar);
            Files.deleteIfExists(gondericiler);
            Files.deleteIfExists(alicilar);
            Files.deleteIfExists(klasor.resolve(".oturum"));
            Files.deleteIfExists(klasor);
        }
    }

    private static String teslimEt(KargoServisi servis, Gonderici gonderici, Alici alici) {
        String no = servis.kargoOlustur(GOREVLI, gonderici, alici, "Kitap").getTakipNo();
        servis.durumGuncelle(GOREVLI, no, KargoDurumu.YOLDA, "Yola çıktı.");
        servis.durumGuncelle(GOREVLI, no, KargoDurumu.DAGITIMDA, "Dağıtıma çıktı.");
        servis.durumGuncelle(GOREVLI, no, KargoDurumu.TESLIM_EDILDI, "Teslim edildi.");
        return no;
    }

    private static void dosyaHatasiniDene(KargoServisi servis, Path kargolar, Path hareketler) throws IOException {
        String ilkKargolar = Files.readString(kargolar);
        String ilkHareketler = Files.readString(hareketler);
        Files.delete(hareketler);
        Files.createDirectory(hareketler);
        try {
            servis.teslimEdilenleriTemizle(GOREVLI);
            throw new AssertionError("Hareket dosyası açılamadığı halde geçmiş silindi.");
        } catch (UncheckedIOException beklenen) {
            kontrol(Files.readString(kargolar).equals(ilkKargolar), "Hata sonrası kargo dosyası değişti.");
            kontrol(servis.tumKargolar(GOREVLI).size() == 3, "Hata sonrası bellekte kayıt kaybı oldu.");
        } finally {
            Files.delete(hareketler);
            Files.writeString(hareketler, ilkHareketler);
        }
    }

    private static void kontrol(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}
