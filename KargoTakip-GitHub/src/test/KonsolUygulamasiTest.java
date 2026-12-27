package test;

import arayuz.KonsolUygulamasi;
import depo.BellekKargoDeposu;
import depo.BellekMusteriDeposu;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import servis.KargoServisi;
import servis.MusteriServisi;

public class KonsolUygulamasiTest {
    public static void main(String[] args) {
        MusteriServisi musteriler = new MusteriServisi(new BellekMusteriDeposu<>(), new BellekMusteriDeposu<>());
        Iterator<String> numaralar = List.of("KRG-12345678", "KRG-87654321").iterator();
        KargoServisi kargolar = new KargoServisi(new BellekKargoDeposu(), numaralar::next);
        KargoGorevlisi gorevli = new KargoGorevlisi("Deniz");
        ilkGirisleriDene(musteriler, kargolar, gorevli);

        String kayit = calistir(musteriler, kargolar,
                "2", "Deniz",
                "1", "1", "Ece", "05550000001", "İzmir", "Konak",
                "1", "2", "Can", "05550000002", "Ankara", "Çankaya",
                "3", "0555 000 0001", "05550000002", "Defter", " Evet ",
                "4", "0", "0");
        kontrolEt(kayit.contains("KRG-12345678"), "Takip numarası gösterilmedi.");
        kontrolEt(kargolar.tumKargolar(gorevli).size() == 1, "Kargo kaydedilmedi.");
        iptalVeHatalariDene(musteriler, kargolar, gorevli);

        calistir(musteriler, kargolar, "2", "Deniz",
                "5", "KRG-12345678", "İptal", "H",
                "5", "KRG-12345678", "/geri",
                "5", "KRG-12345678", "Onay bekleniyor");
        KargoBilgisi ilk = kargolar.kargoSorgula("KRG-12345678").orElseThrow();
        kontrolEt(ilk.getHareketGecmisi().size() == 1, "Onaylanmayan işlem kaydedildi.");

        String guncelleme = calistir(musteriler, kargolar, "2", "Deniz",
                "5", "KRG-12345678", "Araç çıktı", "E",
                "5", "KRG-12345678", "Kurye aldı", "E",
                "5", "KRG-12345678", "Alıcıya verildi", "E",
                "5", "KRG-12345678", "0", "0");
        KargoBilgisi son = kargolar.kargoSorgula("KRG-12345678").orElseThrow();
        kontrolEt(son.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI, "Teslimat tamamlanmadı.");
        kontrolEt(son.getHareketGecmisi().size() == 4, "Hareket sayısı yanlış.");
        kontrolEt(guncelleme.contains("Teslim edilmiş kargonun durumu değiştirilemez."),
                "Teslimden sonra yeni hareket istendi.");

        String bos = calistir(musteriler, kargolar, "2", "Deniz", "4", "0", "0");
        kontrolEt(bos.contains("Bu listede kargo yok.") && !bos.contains("KRG-12345678"),
                "Teslimden sonra aktif liste boş olmalı.");
        kargolar.kargoOlustur(gorevli, son.getGonderici(), son.getAlici(), "Kitap");
        String aktif = calistir(musteriler, kargolar, "2", "Deniz", "4", "0", "0");
        String teslim = calistir(musteriler, kargolar, "2", "Deniz", "7", "0", "0");
        String tumu = calistir(musteriler, kargolar, "2", "Deniz", "8", "0", "0");
        kontrolEt(aktif.contains("KRG-87654321") && !aktif.contains("KRG-12345678"), "Aktif liste hatalı.");
        kontrolEt(teslim.contains("KRG-12345678") && !teslim.contains("KRG-87654321"), "Teslim listesi hatalı.");
        kontrolEt(tumu.contains("KRG-12345678") && tumu.contains("KRG-87654321")
                && tumu.contains("Listelenen kargo sayısı: 2"), "Tüm kargolar eksik.");

        String sonuc = calistir(musteriler, kargolar, "1", "KRG-YOK", "1", " krg-12345678 ", "0");
        kontrolEt(sonuc.contains("Kargo bulunamadı.") && sonuc.contains("Defter")
                && sonuc.contains("Teslim edildi") && !sonuc.contains("Kitap"), "Sorgulama hatalı.");
        kontrolEt(sonuc.contains("Araç çıktı") && sonuc.contains("Kurye aldı")
                && sonuc.contains("Alıcıya verildi") && sonuc.contains("Deniz"), "Hareket geçmişi eksik.");
        kontrolEt(!sonuc.contains("0555000000") && !sonuc.contains("Konak") && !sonuc.contains("Çankaya"),
                "Sorgulamada telefon veya açık adres gösterildi.");
        aliciAkisiniDene(musteriler, kargolar);
        System.out.println("KonsolUygulamasi testleri başarılı.");
    }

    // KRG-12345678 teslim edilmiş, KRG-87654321 yeni kabul edilmiş durumda.
    private static void aliciAkisiniDene(MusteriServisi musteriler, KargoServisi kargolar) {
        String tercih = calistir(musteriler, kargolar,
                "3", "KRG-87654321", "9",
                "3", "KRG-87654321", "abc",
                "3", "KRG-87654321", "4", "8",
                "3", "KRG-87654321", "2", "Ada, daire 5", "1111", "E",
                "3", "KRG-87654321", "2", "Ada, daire 5", "0002", "H",
                "3", "KRG-87654321", "2", "Ada, daire 5", "0002", "E", "0");
        KargoBilgisi yeni = kargolar.kargoSorgula("KRG-87654321").orElseThrow();
        kontrolEt(tercih.contains("Geçersiz seçim.") && tercih.contains("son 4 hanesi eşleşmiyor")
                && yeni.getHareketGecmisi().size() == 2, "Geçersiz veya onaysız talep kaydedildi.");
        kontrolEt(yeni.talepMetni().equals("Komşuya bırak: Ada, daire 5"), "Konsoldan talep verilemedi.");

        String iade = calistir(musteriler, kargolar,
                "3", "KRG-12345678", "1", "Hasarlı", "0002", "E",
                "1", "KRG-12345678",
                "2", "Deniz", "7", "9",
                "5", "KRG-12345678", "Alıcıdan alındı", "E",
                "5", "KRG-12345678", "Göndericiye verildi", "E",
                "5", "KRG-12345678", "0", "0");
        kontrolEt(iade.contains("KRG-12345678    İade talep edildi") && iade.contains("Alıcı talebi: İade et"),
                "İade isteği sorguda görünmedi.");
        kontrolEt(iade.contains("Bu listede kargo yok.") && iade.contains("Listelenen kargo sayısı: 1"),
                "İade isteği listelerde yanlış yerde.");
        kontrolEt(iade.contains("Bu kargonun işlemleri tamamlandı.") && kargolar.kargoSorgula("KRG-12345678")
                .orElseThrow().getGuncelDurum() == KargoDurumu.IADE_EDILDI, "İade tamamlanmadı.");
    }

    private static void ilkGirisleriDene(MusteriServisi musteriler, KargoServisi kargolar, KargoGorevlisi gorevli) {
        String sonuc = calistir(musteriler, kargolar,
                "\uFEFF2", "Özgür Çağrı", "99", "1", "7",
                "1", "1", "Ada", "05550000009", "İzmir", " /GERİ ",
                "1", "1", "Ada", "05550000009", "İzmir");
        kontrolEt(sonuc.contains("GÖREVLİ MENÜSÜ    Özgür Çağrı"), "İlk seçim veya Türkçe ad okunamadı.");
        kontrolEt(sonuc.contains("Geçersiz seçim.") && sonuc.contains("Müşteri türü geçersiz."),
                "Geçersiz menü veya müşteri türü kabul edildi.");
        kontrolEt(sonuc.contains("İşlem iptal edildi.") && musteriler.tumGondericiler(gorevli).isEmpty(),
                "İptal edilen veya yarım kalan müşteri kaydedildi.");
    }

    private static void iptalVeHatalariDene(MusteriServisi musteriler, KargoServisi kargolar, KargoGorevlisi gorevli) {
        for (String cevap : List.of("H", "belki", "/geri", "")) {
            calistir(musteriler, kargolar, "2", "Deniz",
                    "3", "05550000001", "05550000002", "Yeni paket", cevap);
        }
        kontrolEt(kargolar.tumKargolar(gorevli).size() == 1, "Onaysız kargo oluşturuldu.");

        KargoServisi hatali = new KargoServisi(new BellekKargoDeposu(), () -> {
            throw new IllegalStateException("Numara üretilemedi.");
        });
        String sonuc = calistir(musteriler, hatali, "2", "Deniz",
                "3", "05550000001", "05550000002", "Defter", "E", "2", "0", "0");
        kontrolEt(sonuc.contains("Numara üretilemedi.") && sonuc.contains("Göndericiler (1)"),
                "Servis hatasından sonra menüye dönülmedi.");

        // Satırın ilk harfi geldikten sonra bağlantı koparsa tek başına E onay sayılmamalı.
        StringReader metin = new StringReader("2\nDeniz\n5\nKRG-12345678\nDeneme\nE");
        Readable kesikGiris = hedef -> {
            int sayi = metin.read(hedef);
            if (sayi < 0) {
                throw new IOException("Okuma kesildi.");
            }
            return sayi;
        };
        try (Scanner giris = new Scanner(kesikGiris)) {
            new KonsolUygulamasi(musteriler, kargolar, giris, new PrintWriter(new StringWriter())).calistir();
            throw new AssertionError("Okuma hatası normal çıkış sayıldı.");
        } catch (UncheckedIOException beklenen) {
            kontrolEt(kargolar.kargoSorgula("KRG-12345678").orElseThrow().getHareketGecmisi().size() == 1,
                    "Yarım kalan onay kaydedildi.");
        }
    }

    private static String calistir(MusteriServisi musteriler, KargoServisi kargolar, String... satirlar) {
        StringWriter sonuc = new StringWriter();
        try (Scanner giris = new Scanner(String.join("\n", satirlar))) {
            new KonsolUygulamasi(musteriler, kargolar, giris, new PrintWriter(sonuc, true)).calistir();
        }
        return sonuc.toString();
    }

    private static void kontrolEt(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}
