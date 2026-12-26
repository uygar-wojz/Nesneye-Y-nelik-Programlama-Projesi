package test;

import depo.BellekKargoDeposu;
import model.Alici;
import model.Gonderici;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import model.Kullanici;
import servis.KargoServisi;
import servis.RastgeleTakipNoUretici;

public class KargoServisiTest {
    public static void main(String[] args) {
        KargoServisi servis = new KargoServisi(new BellekKargoDeposu(), new RastgeleTakipNoUretici());
        Kullanici gorevli = new KargoGorevlisi("Ali Görevli");
        Gonderici ilayda = new Gonderici("İlayda Palas", "05551112233", "Gaziantep", "Şehitkamil");

        KargoBilgisi birinci = servis.kargoOlustur(gorevli,ilayda,new Alici("Melisa Özdağ", "05554445566", "Kırklareli", "Merkez"),"hediye");
        KargoBilgisi ikinci = servis.kargoOlustur(gorevli,new Gonderici("Ece Demir", "05557778899", "İzmir", "Bornova"),new Alici("Mehmet Can", "05550001122", "Bursa", "Osmangazi"),"Defter");

        kontrolEt(!birinci.getTakipNo().equals(ikinci.getTakipNo()),"İki kargonun takip numarası aynı.");
        kontrolEt(birinci.getGuncelDurum() == KargoDurumu.KABUL_EDILDI && ikinci.getGuncelDurum() == KargoDurumu.KABUL_EDILDI,"Yeni kargoların ilk durumu KABUL_EDILDI olmalı.");
        kontrolEt(servis.kargoSorgula(birinci.getTakipNo()).isPresent() && servis.kargoSorgula(ikinci.getTakipNo()).isPresent(),"Kargolar takip numarasıyla bulunamadı.");
        kontrolEt(!servis.kargoSorgula("KRG-BULUNAMADI").isPresent(),"Olmayan takip numarası için sonuç dönmemeli.");

        kontrolEt(servis.tumKargolar(gorevli).size() == 2,"Tüm kargolar listesinde 2 kargo olmalı.");

        String takipNo = birinci.getTakipNo();
        servis.durumGuncelle(gorevli, takipNo, KargoDurumu.YOLDA, "Araç yola çıktı.");

        KargoBilgisi bulunan = servis.kargoSorgula(takipNo).get();
        kontrolEt(bulunan.getGuncelDurum() == KargoDurumu.YOLDA,"Geçerli durum güncellemesi kaydedilmedi.");

        boolean gecisReddedildi = false;
        try {
            servis.durumGuncelle(
                    gorevli, takipNo, KargoDurumu.TESLIM_EDILDI, "Teslim edildi."
            );
        } catch (IllegalArgumentException hata) {
            gecisReddedildi = true;
        }

        kontrolEt(gecisReddedildi, "YOLDA durumundan teslimata atlandı.");
        kontrolEt(servis.kargoSorgula(takipNo).get().getGuncelDurum() == KargoDurumu.YOLDA,"Geçersiz işlem kargonun durumunu değiştirdi.");

        Kullanici musteri = ilayda;
        boolean yetkiReddedildi = false;
        try {
            servis.durumGuncelle(
                    musteri, takipNo, KargoDurumu.DAGITIMDA, "Dağıtıma çıktı."
            );
        } catch (IllegalArgumentException hata) {
            yetkiReddedildi = true;
        }

        kontrolEt(yetkiReddedildi, "Müşteri kargo durumunu güncelleyebildi.");
        kontrolEt(servis.kargoSorgula(takipNo).get().getGuncelDurum() == KargoDurumu.YOLDA,"Yetkisiz işlem kargonun durumunu değiştirdi.");

        boolean listeReddedildi = false;
        try {
            servis.tumKargolar(musteri);
        } catch (IllegalArgumentException hata) {
            listeReddedildi = true;
        }
        kontrolEt(listeReddedildi, "Müşteri tüm kargoları listeleyebildi.");

        boolean degistirilemedi = false;
        try {
            bulunan.getHareketGecmisi().clear();
        } catch (UnsupportedOperationException hata) {
            degistirilemedi = true;
        }
        kontrolEt(degistirilemedi, "Hareket geçmişi dışarıdan değiştirilebildi.");

        System.out.println("KargoServisi testleri başarılı.");
    }

    private static void kontrolEt(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}