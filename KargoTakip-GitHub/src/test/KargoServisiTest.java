package test;

import depo.BellekKargoDeposu;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import model.Alici;
import model.Gonderici;
import model.Kargo;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import model.KargoHareketi;
import model.Kullanici;
import servis.KargoServisi;
import servis.RastgeleTakipNoUretici;

public class KargoServisiTest {
    private static final KargoGorevlisi GOREVLI = new KargoGorevlisi("Ali Görevli");
    private static final Gonderici GONDERICI = new Gonderici("İlayda", "05551112233", "İzmir", "Bornova");
    private static final Alici ALICI = new Alici("Melisa", "05554445566", "Kırklareli", "Merkez");

    public static void main(String[] args) {
        kayitVeYetkiyiDene();
        kopyalariDene();
        numaraCakismasiniDene();
        System.out.println("KargoServisi testleri başarılı.");
    }

    private static void kayitVeYetkiyiDene() {
        KargoServisi servis = new KargoServisi(new BellekKargoDeposu(), new RastgeleTakipNoUretici());
        KargoBilgisi birinci = servis.kargoOlustur(GOREVLI, GONDERICI, ALICI, "  Hediye\r\nkutusu  ");
        KargoBilgisi ikinci = servis.kargoOlustur(GOREVLI, GONDERICI, ALICI, "Defter");
        String no = birinci.getTakipNo();
        kontrolEt(no.matches("KRG-[1-9][0-9]{7}") && !no.equals(ikinci.getTakipNo()), "Takip numarası hatalı.");
        kontrolEt(birinci.getGuncelDurum() == KargoDurumu.KABUL_EDILDI
                && ikinci.getGuncelDurum() == KargoDurumu.KABUL_EDILDI, "İlk durum yanlış.");
        kontrolEt(birinci.getPaketAciklamasi().equals("Hediye kutusu"), "Paket açıklaması temizlenmedi.");
        kontrolEt(servis.kargoSorgula("\u00a0" + no.toLowerCase(Locale.ROOT) + " ").isPresent()
                && servis.kargoSorgula(ikinci.getTakipNo()).isPresent(), "Kargo bulunamadı.");
        kontrolEt(servis.kargoSorgula("KRG-BULUNAMADI").isEmpty(), "Olmayan kargo bulundu.");
        hataBekle(() -> servis.kargoSorgula(null));
        hataBekle(() -> servis.kargoSorgula("\t\u00a0"));
        hataBekle(() -> servis.durumGuncelle(GOREVLI, "YOK", KargoDurumu.YOLDA, "Yolda"));
        hataBekle(() -> servis.durumGuncelle(GOREVLI, no, KargoDurumu.YOLDA, "  "));
        servis.durumGuncelle(GOREVLI, no, KargoDurumu.YOLDA, "Araç\tyola çıktı.");
        KargoBilgisi bulunan = servis.kargoSorgula(no).orElseThrow();
        kontrolEt(bulunan.getGuncelDurum() == KargoDurumu.YOLDA
                && bulunan.getHareketGecmisi().get(1).getAciklama().equals("Araç yola çıktı."),
                "Geçerli durum güncellemesi kaydedilmedi.");
        hataBekle(() -> servis.durumGuncelle(GOREVLI, no, KargoDurumu.TESLIM_EDILDI, "Teslim"));

        for (Kullanici kisi : new Kullanici[] {GONDERICI, ALICI, null}) {
            hataBekle(() -> servis.kargoOlustur(kisi, GONDERICI, ALICI, "Paket"));
            hataBekle(() -> servis.durumGuncelle(kisi, no, KargoDurumu.DAGITIMDA, "Dağıtımda"));
            hataBekle(() -> servis.tumKargolar(kisi));
        }
        kontrolEt(servis.tumKargolar(GOREVLI).size() == 2, "Yetkisiz kargo oluşturuldu.");
        kontrolEt(servis.kargoSorgula(no).orElseThrow().getHareketGecmisi().size() == 2,
                "Geçersiz veya yetkisiz işlem kaydı değiştirdi.");
    }

    private static void kopyalariDene() {
        KargoServisi servis = new KargoServisi(new BellekKargoDeposu(), () -> "KRG-12345678");
        KargoBilgisi yeni = servis.kargoOlustur(GOREVLI, GONDERICI, ALICI, "Kitap");
        String no = yeni.getTakipNo();
        KargoBilgisi sorgu = servis.kargoSorgula(no).orElseThrow();
        KargoBilgisi satir = servis.tumKargolar(GOREVLI).get(0);
        for (KargoBilgisi bilgi : List.of(yeni, sorgu, satir)) {
            // Arayüzü somut sınıfa çeviren biri bile depoya yetkisiz hareket ekleyememeli.
            if (bilgi instanceof Kargo) {
                ((Kargo) bilgi).hareketEkle(new KargoHareketi(LocalDateTime.now(),
                        KargoDurumu.YOLDA, "Yola çıktı", "Yetkisiz"));
            }
            kontrolEt(servis.kargoSorgula(no).orElseThrow().getGuncelDurum() == KargoDurumu.KABUL_EDILDI,
                    "Servisten alınan nesneyle kayıt değiştirilebildi.");
        }
        try {
            sorgu.getHareketGecmisi().clear();
            throw new AssertionError("Hareket geçmişi değiştirilebildi.");
        } catch (UnsupportedOperationException beklenen) {
            // Geçmiş salt okunur olmalı.
        }
    }

    private static void numaraCakismasiniDene() {
        BellekKargoDeposu depo = new BellekKargoDeposu();
        var numaralar = List.of("KRG-1", " krg-1 ", "krg-2").iterator();
        KargoServisi servis = new KargoServisi(depo, numaralar::next);
        servis.kargoOlustur(GOREVLI, GONDERICI, ALICI, "İlk");
        String ikinci = servis.kargoOlustur(GOREVLI, GONDERICI, ALICI, "İkinci").getTakipNo();
        kontrolEt(ikinci.equals("KRG-2"), "Çakışan takip numarası yeniden üretilmedi.");

        // Üretici sürekli aynı numarayı verirse testin kendisi de askıda kalmasın.
        int[] deneme = {0};
        KargoServisi tekrarlayan = new KargoServisi(depo, () -> {
            if (++deneme[0] > 100) {
                throw new AssertionError("Numara üretiminin deneme sınırı yok.");
            }
            return "KRG-1";
        });
        try {
            tekrarlayan.kargoOlustur(GOREVLI, GONDERICI, ALICI, "Üçüncü");
            throw new AssertionError("Aynı numarayla yeni kargo kaydedildi.");
        } catch (IllegalStateException beklenen) {
            kontrolEt(servis.tumKargolar(GOREVLI).size() == 2
                    && servis.kargoSorgula("KRG-1").orElseThrow().getPaketAciklamasi().equals("İlk"),
                    "Üretim hatası eski kayıtları bozdu.");
        }
    }

    private static void hataBekle(Runnable islem) {
        try {
            islem.run();
        } catch (IllegalArgumentException beklenen) {
            return;
        }
        throw new AssertionError("Geçersiz veya yetkisiz işlem kabul edildi.");
    }

    private static void kontrolEt(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}
