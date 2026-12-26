package test;

import arayuz.KonsolUygulamasi;
import depo.BellekKargoDeposu;
import depo.BellekMusteriDeposu;
import java.io.PrintWriter;
import java.io.StringWriter;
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

        String kayit = calistir(musteriler, kargolar,
                "2", "Deniz",
                "1", "1", "Ece", "05550000001", "İzmir", "Konak",
                "1", "2", "Can", "05550000002", "Ankara", "Çankaya",
                "3", "05550000001", "05550000002", "Defter", "E",
                "4", "0", "0");
        kontrolEt(kayit.contains("KRG-12345678"), "Takip numarası gösterilmedi.");
        kontrolEt(kargolar.tumKargolar(gorevli).size() == 1, "Kargo kaydedilmedi.");

        calistir(musteriler, kargolar, "2", "Deniz",
                "5", "KRG-12345678", "İptal", "H",
                "5", "KRG-12345678", "/geri",
                "5", "KRG-12345678", "Onay bekleniyor");
        KargoBilgisi ilk = kargolar.kargoSorgula("KRG-12345678").orElseThrow();
        kontrolEt(ilk.getHareketGecmisi().size() == 1, "Onaylanmayan işlem kaydedildi.");

        calistir(musteriler, kargolar, "2", "Deniz",
                "5", "KRG-12345678", "Araç çıktı", "E",
                "5", "KRG-12345678", "Kurye aldı", "E",
                "5", "KRG-12345678", "Alıcıya verildi", "E",
                "5", "KRG-12345678", "0", "0");
        KargoBilgisi son = kargolar.kargoSorgula("KRG-12345678").orElseThrow();
        kontrolEt(son.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI, "Teslimat tamamlanmadı.");
        kontrolEt(son.getHareketGecmisi().size() == 4, "Hareket sayısı yanlış.");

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

        String sonuc = calistir(musteriler, kargolar, "1", "KRG-YOK", "1", "krg-12345678", "0");
        kontrolEt(sonuc.contains("Kargo bulunamadı.") && sonuc.contains("Defter")
                && sonuc.contains("Teslim edildi") && !sonuc.contains("Kitap"), "Sorgulama hatalı.");
        kontrolEt(sonuc.contains("Araç çıktı") && sonuc.contains("Kurye aldı")
                && sonuc.contains("Alıcıya verildi") && sonuc.contains("Deniz"), "Hareket geçmişi eksik.");
        kontrolEt(!sonuc.contains("0555000000") && !sonuc.contains("Konak") && !sonuc.contains("Çankaya"),
                "Sorgulamada telefon veya açık adres gösterildi.");
        System.out.println("KonsolUygulamasi testleri başarılı.");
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
