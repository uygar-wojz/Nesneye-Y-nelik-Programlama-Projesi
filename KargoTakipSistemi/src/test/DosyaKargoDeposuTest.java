package test;

import depo.DosyaKargoDeposu;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import log.DosyaHareketLogu;
import model.Alici;
import model.Gonderici;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import model.Kullanici;
import servis.KargoServisi;
import servis.RastgeleTakipNoUretici;

public class DosyaKargoDeposuTest {
    public static void main(String[] args) throws IOException {
        
        Path klasor = Files.createTempDirectory("kargo-test");
        Path kargoDosyasi = klasor.resolve("kargolar.log");
        Path hareketDosyasi = klasor.resolve("hareketler.log");

        try {
            Kullanici gorevli = new KargoGorevlisi("Ali Görevli");

            KargoServisi ilkAcilis = servisKur(kargoDosyasi, hareketDosyasi);
            kontrolEt(ilkAcilis.tumKargolar(gorevli).isEmpty(), "Dosya yokken liste boş olmalı.");

            Gonderici gonderici = new Gonderici("İlayda Palas", "05551112233", "Gaziantep", "Şehitkamil\nNo\t5");
            Alici alici = new Alici("Melisa Özdağ", "05554445566", "Kırklareli", "Merkez");
            String takipNo = ilkAcilis.kargoOlustur(gorevli, gonderici, alici, "hediye").getTakipNo();
            ilkAcilis.durumGuncelle(gorevli, takipNo, KargoDurumu.YOLDA, "Araç yola çıktı.");

            
            KargoServisi ikinciAcilis = servisKur(kargoDosyasi, hareketDosyasi);
            kontrolEt(ikinciAcilis.kargoSorgula(takipNo).isPresent(), "Kargo dosyadan geri gelmedi.");

            KargoBilgisi yuklenen = ikinciAcilis.kargoSorgula(takipNo).get();
            kontrolEt(yuklenen.getGuncelDurum() == KargoDurumu.YOLDA, "Güncel durum geri gelmedi.");
            kontrolEt(yuklenen.getHareketGecmisi().size() == 2, "Geçmişte 2 hareket olmalı.");
            kontrolEt(yuklenen.getHareketGecmisi().get(1).getAciklama().equals("Araç yola çıktı."), "Hareket açıklaması geri gelmedi.");
            kontrolEt(yuklenen.getGonderici().getAd().equals("İlayda Palas"), "Gönderici adı geri gelmedi.");
            kontrolEt(yuklenen.getGonderici().getAdres().equals("Şehitkamil No 5"), "Adresteki satır sonu ve tab temizlenmedi.");
            kontrolEt(yuklenen.getAlici().getAd().equals("Melisa Özdağ"), "Alıcı adı geri gelmedi.");
            kontrolEt(yuklenen.getPaketAciklamasi().equals("hediye"), "Paket açıklaması geri gelmedi.");

            ikinciAcilis.durumGuncelle(gorevli, takipNo, KargoDurumu.DAGITIMDA, "Dağıtıma çıktı.");
            kontrolEt(satirSayisi(kargoDosyasi) == 1, "Kargo satırı tekrar yazıldı.");
            kontrolEt(satirSayisi(hareketDosyasi) == 3, "Log dosyasında 3 hareket olmalı.");

            Files.writeString(kargoDosyasi, "\nyarım\tsatır\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            KargoServisi ucuncuAcilis = servisKur(kargoDosyasi, hareketDosyasi);
            kontrolEt(ucuncuAcilis.tumKargolar(gorevli).size() == 1, "Bozuk satırlar atlanmadı.");
            kontrolEt(ucuncuAcilis.kargoSorgula(takipNo).get().getGuncelDurum() == KargoDurumu.DAGITIMDA, "Son durum geri gelmedi.");
        } finally {
            Files.deleteIfExists(kargoDosyasi);
            Files.deleteIfExists(hareketDosyasi);
            Files.deleteIfExists(klasor);
        }

        System.out.println("DosyaKargoDeposu testleri başarılı.");
    }

    private static KargoServisi servisKur(Path kargoDosyasi, Path hareketDosyasi) {
        DosyaKargoDeposu depo = new DosyaKargoDeposu(kargoDosyasi, new DosyaHareketLogu(hareketDosyasi));
        return new KargoServisi(depo, new RastgeleTakipNoUretici());
    }

    private static int satirSayisi(Path dosya) throws IOException {
        return Files.readAllLines(dosya, StandardCharsets.UTF_8).size();
    }

    private static void kontrolEt(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}
