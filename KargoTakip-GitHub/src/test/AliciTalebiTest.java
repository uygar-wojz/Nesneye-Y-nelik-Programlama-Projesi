package test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import model.Alici;
import model.AliciTalebi;
import model.Gonderici;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import servis.KargoServisi;
import servis.UygulamaServisleri;

public class AliciTalebiTest {
    private static final KargoGorevlisi GOREVLI = new KargoGorevlisi("Şube Görevlisi");
    private static final String KOD = "0002";

    public static void main(String[] args) throws IOException {
        Path klasor = Files.createTempDirectory("alici-talebi-");
        try {
            akislariDene(klasor);
            eskiKayitlariDene(klasor);
            System.out.println("Alıcı talebi testleri başarılı.");
        } finally {
            try (Stream<Path> dosyalar = Files.list(klasor)) {
                for (Path dosya : dosyalar.collect(Collectors.toList())) {
                    Files.delete(dosya);
                }
            }
            Files.delete(klasor);
        }
    }

    private static void akislariDene(Path klasor) throws IOException {
        String tercih;
        String iptal;
        String yoldaIptal;
        String iade;
        String teslim;
        try (UygulamaServisleri sistem = new UygulamaServisleri(klasor)) {
            KargoServisi servis = sistem.getKargoServisi();
            Gonderici gonderici = sistem.getMusteriServisi()
                    .gondericiEkle(GOREVLI, "Ege", "05550000001", "İzmir", "Konak");
            Alici alici = sistem.getMusteriServisi()
                    .aliciEkle(GOREVLI, "Can", "05550000002", "Ankara", "Çankaya");
            tercih = yeni(servis, gonderici, alici);
            iptal = yeni(servis, gonderici, alici);
            yoldaIptal = yeni(servis, gonderici, alici);
            iade = yeni(servis, gonderici, alici);
            teslim = yeni(servis, gonderici, alici);

            dogrulamayiDene(servis, tercih);
            tercihleriDene(servis, tercih);
            iptaliDene(servis, iptal, yoldaIptal);

            ilerlet(servis, iade, 3);
            ilerlet(servis, teslim, 3);
            hataBekle("Talepsiz iade", () -> servis.durumGuncelle(GOREVLI, iade, KargoDurumu.IADE_SURECINDE, "Geri"));
            hataBekle("Teslimden sonra iptal", () -> servis.talepOlustur(iade, KOD, AliciTalebi.IPTAL, "Geç"));
            servis.talepOlustur(iade, KOD, AliciTalebi.IADE, "Ürün hasarlı");
            KargoBilgisi istek = bul(servis, iade);
            kontrol(istek.durumMetni().equals("İade talep edildi") && istek.aktifMi() && istek.iadeVeyaIptalMi(),
                    "İade isteği gönderi durumunda görünmedi.");
            kontrol(istek.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI, "Alıcı durumu kendisi değiştirdi.");
            hataBekle("İkinci iade", () -> servis.talepOlustur(iade, KOD, AliciTalebi.IADE, "Tekrar"));

            // Bekleyen iadesi olan teslimat geçmiş temizlenirken silinmemeli.
            kontrol(servis.teslimEdilenleriTemizle(GOREVLI) == 1, "Yalnız iadesiz teslimat silinmeliydi.");
            kontrol(servis.kargoSorgula(teslim).isEmpty() && servis.kargoSorgula(iade).isPresent(),
                    "İade bekleyen kargo silindi.");
        }

        try (UygulamaServisleri sistem = new UygulamaServisleri(klasor)) {
            KargoServisi servis = sistem.getKargoServisi();
            KargoBilgisi istek = bul(servis, iade);
            kontrol(istek.durumMetni().equals("İade talep edildi")
                    && istek.getAktifTalep().getAciklama().equals("Ürün hasarlı"), "İade isteği dosyadan okunmadı.");
            servis.durumGuncelle(GOREVLI, iade, KargoDurumu.IADE_SURECINDE, "Alıcıdan alındı");
            kontrol(bul(servis, iade).durumMetni().equals("İade sürecinde"), "İade durumu ilerlemedi.");
            servis.durumGuncelle(GOREVLI, iade, KargoDurumu.IADE_EDILDI, "Göndericiye verildi");
            KargoBilgisi son = bul(servis, iade);
            kontrol(!son.aktifMi() && son.iadeVeyaIptalMi() && son.durumMetni().equals("İade edildi"),
                    "İade tamamlanmadı.");
            kontrol(servis.teslimEdilenleriTemizle(GOREVLI) == 0, "İade kaydı teslim geçmişiyle silindi.");

            kontrol(bul(servis, tercih).talepMetni().equals("Komşuya bırak: Ada, daire 5"), "Tercih okunmadı.");
            kontrol(bul(servis, iptal).getGuncelDurum() == KargoDurumu.IPTAL_EDILDI, "İptal okunmadı.");
            kontrol(bul(servis, yoldaIptal).getGuncelDurum() == KargoDurumu.IADE_SURECINDE, "Geri dönüş okunmadı.");
        }
    }

    private static void dogrulamayiDene(KargoServisi servis, String no) {
        for (String kod : new String[] {null, "", "0001", "002", "50000002", "abcd"}) {
            hataBekle("Telefon " + kod, () -> servis.talepOlustur(no, kod, AliciTalebi.EVDEYIM, ""));
        }
        hataBekle("Boş talep", () -> servis.talepOlustur(no, KOD, null, ""));
        hataBekle("Komşu adı yok", () -> servis.talepOlustur(no, KOD, AliciTalebi.KOMSUYA_BIRAK, " "));
        hataBekle("Teslimden önce iade", () -> servis.talepOlustur(no, KOD, AliciTalebi.IADE, "Neden"));
        hataBekle("Olmayan kargo", () -> servis.talepOlustur("KRG-YOK", KOD, AliciTalebi.EVDEYIM, ""));
        hataBekle("Sıfır gün", () -> AliciTalebi.gecikmeGunu(0));
        hataBekle("Sekiz gün", () -> AliciTalebi.gecikmeGunu(8));
        kontrol(bul(servis, no).getHareketGecmisi().size() == 1, "Reddedilen talep kaydedildi.");
    }

    private static void tercihleriDene(KargoServisi servis, String no) {
        servis.talepOlustur(no, KOD, AliciTalebi.EVDEYIM, null);
        servis.talepOlustur(no, KOD, AliciTalebi.GECIKTIR, AliciTalebi.gecikmeGunu(7));
        servis.talepOlustur(no, KOD, AliciTalebi.KOMSUYA_BIRAK, "Ada, daire 5");
        KargoBilgisi kargo = bul(servis, no);
        kontrol(kargo.talepMetni().equals("Komşuya bırak: Ada, daire 5"), "Son tercih geçerli olmalı.");
        kontrol(kargo.durumMetni().equals("Kabul edildi") && kargo.sonrakiDurum() == KargoDurumu.YOLDA,
                "Tercih kargonun yolunu değiştirdi.");
        ilerlet(servis, no, 2);
        kontrol(bul(servis, no).getAktifTalep() != null, "Tercih dağıtıma kadar korunmalı.");
    }

    private static void iptaliDene(KargoServisi servis, String no, String yoldaki) {
        servis.talepOlustur(no, KOD, AliciTalebi.IPTAL, "Vazgeçtim");
        hataBekle("İptal isterken yola çıkma",
                () -> servis.durumGuncelle(GOREVLI, no, KargoDurumu.YOLDA, "Yola çıktı"));
        hataBekle("İptal isterken başka talep", () -> servis.talepOlustur(no, KOD, AliciTalebi.EVDEYIM, ""));
        servis.durumGuncelle(GOREVLI, no, KargoDurumu.IPTAL_EDILDI, "İptal onaylandı");
        kontrol(!bul(servis, no).aktifMi(), "İptal edilen kargo aktif kaldı.");

        // Yola çıkmış kargo iptal edilince göndericiye döner.
        ilerlet(servis, yoldaki, 1);
        servis.talepOlustur(yoldaki, KOD, AliciTalebi.IPTAL, "Vazgeçtim");
        kontrol(bul(servis, yoldaki).durumMetni().equals("İptal talep edildi"), "İptal isteği görünmedi.");
        servis.durumGuncelle(GOREVLI, yoldaki, KargoDurumu.IADE_SURECINDE, "Geri dönüyor");
    }

    // Önceki sürümlerin beş alanlı hareketleri değişmeden okunmalı, altıncı alanı bozuk satır reddedilmeli.
    private static void eskiKayitlariDene(Path klasor) throws IOException {
        Path hareketler = klasor.resolve("hareketler.log");
        Files.writeString(klasor.resolve("kargolar.log"),
                "KRG-1\tEge\t05550000001\tİzmir\tKonak\tCan\t05550000002\tAnkara\tÇankaya\tKitap\n");
        String eski = "2026-01-01T10:00\tKRG-1\tKABUL_EDILDI\tDeniz\tKargo kabul edildi.\n";
        Files.writeString(hareketler, eski);
        try (UygulamaServisleri sistem = new UygulamaServisleri(klasor)) {
            kontrol(bul(sistem.getKargoServisi(), "KRG-1").getAktifTalep() == null, "Eski kayıtta talep çıktı.");
        }
        kontrol(Files.readString(hareketler).equals(eski), "Eski kayıt yalnız okunurken değişti.");
        for (String bozuk : List.of("\tBILINMEYEN", "\tIADE", "\tEVDEYIM\tfazla")) {
            Files.writeString(hareketler, eski + "2026-01-01T11:00\tKRG-1\tKABUL_EDILDI\tCan\tNot" + bozuk + "\n");
            hataBekle("Bozuk talep kaydı" + bozuk, () -> new UygulamaServisleri(klasor));
        }
    }

    private static void ilerlet(KargoServisi servis, String no, int adim) {
        for (int i = 0; i < adim; i++) {
            servis.durumGuncelle(GOREVLI, no, bul(servis, no).sonrakiDurum(), "Adım " + i);
        }
    }

    private static String yeni(KargoServisi servis, Gonderici gonderici, Alici alici) {
        return servis.kargoOlustur(GOREVLI, gonderici, alici, "Kitap").getTakipNo();
    }

    private static KargoBilgisi bul(KargoServisi servis, String no) {
        return servis.kargoSorgula(no).orElseThrow();
    }

    private static void hataBekle(String senaryo, Runnable islem) {
        try {
            islem.run();
        } catch (IllegalArgumentException beklenen) {
            return;
        }
        throw new AssertionError("Reddedilmesi gereken işlem kabul edildi. " + senaryo);
    }

    private static void kontrol(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }
}
