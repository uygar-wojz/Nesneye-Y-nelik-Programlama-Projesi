package test;

import depo.BellekMusteriDeposu;
import model.Alici;
import model.Gonderici;
import model.KargoGorevlisi;
import model.Kullanici;
import servis.MusteriServisi;

public class MusteriServisiTest {
    public static void main(String[] args) {
        MusteriServisi servis = new MusteriServisi(new BellekMusteriDeposu<Gonderici>(),new BellekMusteriDeposu<Alici>());
        Kullanici gorevli = new KargoGorevlisi("Ali Görevli");

        Gonderici gonderici = servis.gondericiEkle(gorevli, "İlayda Palas", "0555 111 22 33", "Gaziantep", "Şehitkamil");
        kontrolEt(gonderici.getTelefon().equals("05551112233"),"Telefon numarasındaki boşluklar temizlenmedi.");
        kontrolEt(servis.gondericiBul(gorevli, "05551112233").isPresent(),"Eklenen gönderici telefonla bulunamadı.");
        kontrolEt(servis.gondericiBul(gorevli, "0555 111 22 33").isPresent(),"Boşluklu telefonla arama çalışmadı.");

        
        servis.aliciEkle(gorevli, "İlayda Palas", "05551112233", "Gaziantep", "Şehitkamil");
        kontrolEt(servis.tumGondericiler(gorevli).size() == 1 && servis.tumAlicilar(gorevli).size() == 1,"Gönderici ve alıcı listeleri hatalı.");

        hataBekle("Aynı telefonla ikinci gönderici", () -> servis.gondericiEkle(gorevli, "Başka Biri", "05551112233", "Ankara", "Çankaya"));
        hataBekle("Geçersiz telefon", () -> servis.gondericiEkle(gorevli, "Ece Demir", "12ab", "İzmir", "Bornova"));
        hataBekle("Boş adres", () -> servis.aliciEkle(gorevli, "Ece Demir", "05557778899", "İzmir", " "));
        hataBekle("Müşterinin müşteri eklemesi", () -> servis.gondericiEkle(gonderici, "Ece Demir", "05557778899", "İzmir", "Bornova"));
        hataBekle("Müşterinin müşteri listelemesi", () -> servis.tumAlicilar(gonderici));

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
        throw new AssertionError("Hata bekleniyordu ama gelmedi: " + senaryo);
    }
}