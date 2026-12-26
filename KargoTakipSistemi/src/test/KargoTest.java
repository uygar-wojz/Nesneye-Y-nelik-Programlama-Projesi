package test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import model.Alici;
import model.Gonderici;
import model.Kargo;
import model.KargoDurumu;
import model.KargoHareketi;

public class KargoTest {
    public static void main(String[] args) {
        KargoHareketi ilkHareket = new KargoHareketi(LocalDateTime.now(),KargoDurumu.KABUL_EDILDI,"Kargo şubede teslim alındı.","Ali Görevli");

        Kargo kargo = new Kargo("KRG001",new Gonderici("İlayda Palas", "05551112233", "GAZİANTEP", "Şehitkamil"),new Alici("Melisa Özdağ", "05554445566", "KIRKLARELİ", "Merkez"),"hediye",Collections.singletonList(ilkHareket));

        System.out.println("Takip numarası: " + kargo.getTakipNo());
        System.out.println("Güncel durum: " + kargo.getGuncelDurum());
        System.out.println("İlk hareket: " + kargo.getHareketGecmisi().get(0).getAciklama());

        KargoHareketi yolaCikis = new KargoHareketi(LocalDateTime.now(),KargoDurumu.YOLDA,"Kargo şubeden çıktı.","Ali Görevli");

        kargo.hareketEkle(yolaCikis);

        System.out.println("\nGüncelleme sonrası durum: " + kargo.getGuncelDurum());
        System.out.println("Hareket geçmişi:");

        for (KargoHareketi hareket : kargo.getHareketGecmisi()) {
            System.out.println(hareket.getDurum() + " - " + hareket.getAciklama());
        }

        System.out.println("\ntoString: " + kargo);
        System.out.println("Gönderici: " + kargo.getGonderici());

        LocalDateTime simdi = LocalDateTime.now();

        hataBekle("YOLDA ile başlayan kargo", () -> new Kargo("KRG002",new Gonderici("A", "05550000001", "İzmir", "Konak"), new Alici("B", "05550000002", "Bursa", "Nilüfer"), "kitap",Collections.singletonList(new KargoHareketi(simdi, KargoDurumu.YOLDA, "x", "Ali"))));

        hataBekle("KABUL_EDILDI'den TESLIM_EDILDI'ye atlayan geçmiş", () -> new Kargo("KRG003",new Gonderici("A", "05550000001", "İzmir", "Konak"), new Alici("B", "05550000002", "Bursa", "Nilüfer"), "kitap",Arrays.asList(new KargoHareketi(simdi, KargoDurumu.KABUL_EDILDI, "x", "Ali"),new KargoHareketi(simdi, KargoDurumu.TESLIM_EDILDI, "y", "Ali"))));

        hataBekle("Tarihi geriye giden hareket", () -> kargo.hareketEkle(new KargoHareketi(simdi.minusDays(5), KargoDurumu.DAGITIMDA, "z", "Ali")));

        Kargo listOfIle = new Kargo("KRG004",new Gonderici("A", "05550000001", "İzmir", "Konak"), new Alici("B", "05550000002", "Bursa", "Nilüfer"), "kitap",List.of(new KargoHareketi(simdi, KargoDurumu.KABUL_EDILDI, "x", "Ali")));
        if (listOfIle.getGuncelDurum() != KargoDurumu.KABUL_EDILDI) {
            throw new AssertionError("List.of ile oluşturulan kargo hatalı.");
        }

        System.out.println("\nKargo doğrulama testleri başarılı.");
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
