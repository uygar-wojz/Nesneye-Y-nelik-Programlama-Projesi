package test;

import depo.BellekMusteriDeposu;
import model.Alici;
import model.Gonderici;
import model.KargoGorevlisi;
import model.Kullanici;
import servis.MusteriServisi;

public class MusteriServisiTest {
    public static void main(String[] args) {
        MusteriServisi servis = new MusteriServisi(new BellekMusteriDeposu<>(), new BellekMusteriDeposu<>());
        Kullanici gorevli = new KargoGorevlisi("Ali Görevli");
        Gonderici gonderici = servis.gondericiEkle(gorevli, "\u00a0İlayda\tPalas ", "0555 111 22 33",
                " Gaziantep ", " Şehitkamil\r\nNo\t5 ");
        kontrolEt(gonderici.getAd().equals("İlayda Palas") && gonderici.getSehir().equals("Gaziantep")
                && gonderici.getAdres().equals("Şehitkamil No 5"), "Müşteri bilgileri temizlenmedi.");
        kontrolEt(gonderici.getTelefon().equals("05551112233"), "Telefon numarasındaki boşluklar temizlenmedi.");
        kontrolEt(servis.gondericiBul(gorevli, "05551112233").isPresent(), "Eklenen gönderici bulunamadı.");
        kontrolEt(servis.gondericiBul(gorevli, "0555\u00a0111\u202f22 33").isPresent(),
                "Özel boşluk içeren telefonla arama çalışmadı.");

        Alici alici = servis.aliciEkle(gorevli, "İlayda Palas", "05551112233", "Gaziantep", "Şehitkamil");
        servis.gondericiEkle(gorevli, "İlayda Palas", "5551112233", "Gaziantep", "Şehitkamil");
        kontrolEt(servis.gondericiBul(gorevli, "5551112233").isPresent(), "10 haneli numara bulunamadı.");
        hataBekle("Aynı telefonla ikinci gönderici",
                () -> servis.gondericiEkle(gorevli, "Başka Biri", "05551112233", "Ankara", "Çankaya"));
        hataBekle("Aynı telefonla ikinci alıcı",
                () -> servis.aliciEkle(gorevli, "Başka Biri", "0555 111 22 33", "Ankara", "Çankaya"));
        for (String telefon : new String[] {null, "", "12ab", "0555111a233", "555111223", "000555111223"}) {
            hataBekle("Geçersiz telefon", () -> servis.gondericiEkle(gorevli, "Ece", telefon, "İzmir", "Bornova"));
        }
        hataBekle("Boş adres", () -> servis.aliciEkle(gorevli, "Ece", "05557778899", "İzmir", "\u00a0"));
        hataBekle("Boş şehir", () -> servis.aliciEkle(gorevli, "Ece", "05557778899", " ", "Bornova"));
        hataBekle("Boş ad", () -> servis.aliciEkle(gorevli, "\u202f", "05557778899", "İzmir", "Bornova"));
        for (Kullanici kisi : new Kullanici[] {gonderici, alici, null}) {
            hataBekle("Yetkisiz müşteri ekleme",
                    () -> servis.gondericiEkle(kisi, "Ece", "05557778899", "İzmir", "Bornova"));
            hataBekle("Yetkisiz müşteri listeleme", () -> servis.tumAlicilar(kisi));
            hataBekle("Yetkisiz arama", () -> servis.gondericiBul(kisi, "05551112233"));
        }
        kontrolEt(servis.tumGondericiler(gorevli).size() == 2 && servis.tumAlicilar(gorevli).size() == 1,
                "Gönderici ve alıcı listeleri hatalı.");
        System.out.println("MusteriServisi testleri başarılı.");
    }

    private static void kontrolEt(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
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
