package arayuz;

import java.io.Console;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.CancellationException;
import java.util.function.Predicate;
import model.Alici;
import model.Gonderici;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import model.KargoHareketi;
import model.Musteri;
import servis.KargoServisi;
import servis.MusteriServisi;
import servis.UygulamaServisleri;

public class KonsolUygulamasi {
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final MusteriServisi musteriServisi;
    private final KargoServisi kargoServisi;
    private final Scanner giris;
    private final PrintWriter cikis;

    public KonsolUygulamasi(MusteriServisi musteriServisi, KargoServisi kargoServisi,
            Scanner giris, PrintWriter cikis) {
        this.musteriServisi = musteriServisi;
        this.kargoServisi = kargoServisi;
        this.giris = giris;
        this.cikis = cikis;
    }

    public static void main(String[] args) {
        Console konsol = System.console();
        Scanner giris = konsol == null ? new Scanner(System.in, StandardCharsets.UTF_8)
                : new Scanner(konsol.reader());
        PrintWriter cikis = konsol == null ? new PrintWriter(System.out, true, StandardCharsets.UTF_8)
                : konsol.writer();

        try (UygulamaServisleri sistem = new UygulamaServisleri()) {
            KonsolUygulamasi uygulama = new KonsolUygulamasi(
                    sistem.getMusteriServisi(), sistem.getKargoServisi(), giris, cikis);
            uygulama.calistir();
        } catch (UncheckedIOException | IllegalStateException | IllegalArgumentException | DateTimeException hata) {
            cikis.println("Uygulama hatası: " + hata.getMessage());
            cikis.flush();
            System.exit(1);
        }
    }

    public void calistir() {
        KargoGorevlisi gorevli = null;
        cikis.println("KARGO TAKİP VE YÖNETİM SİSTEMİ");
        cikis.println("Bir işlemden vazgeçmek için /geri yazın.");

        while (true) {
            try {
                if (gorevli == null) {
                    cikis.println("\n1  Gönderici veya alıcı olarak kargo sorgula");
                    cikis.println("2  Kargo görevlisi");
                    cikis.println("0  Çıkış");

                    switch (oku("Seçim")) {
                        case "1":
                            kargoSorgula();
                            break;
                        case "2":
                            gorevli = new KargoGorevlisi(oku("Görevlinin adı ve soyadı"));
                            break;
                        case "0":
                            return;
                        default:
                            cikis.println("Geçersiz seçim.");
                    }
                } else {
                    cikis.println("\nGÖREVLİ MENÜSÜ    " + gorevli.getAd());
                    cikis.println("1  Müşteri ekle");
                    cikis.println("2  Müşterileri listele");
                    cikis.println("3  Kargo oluştur");
                    cikis.println("4  Aktif kargoları listele");
                    cikis.println("5  Kargo durumunu güncelle");
                    cikis.println("6  Kargo sorgula");
                    cikis.println("7  Teslim edilen kargoları listele");
                    cikis.println("8  Tüm kargoları listele");
                    cikis.println("0  Ana menüye dön");

                    switch (oku("Seçim")) {
                        case "1":
                            musteriEkle(gorevli);
                            break;
                        case "2":
                            musterileriListele("Göndericiler", musteriServisi.tumGondericiler(gorevli));
                            musterileriListele("Alıcılar", musteriServisi.tumAlicilar(gorevli));
                            break;
                        case "3":
                            kargoOlustur(gorevli);
                            break;
                        case "4":
                            kargolariListele(gorevli, "Aktif kargolar",
                                    kargo -> kargo.getGuncelDurum() != KargoDurumu.TESLIM_EDILDI);
                            break;
                        case "5":
                            durumGuncelle(gorevli);
                            break;
                        case "6":
                            kargoSorgula();
                            break;
                        case "7":
                            kargolariListele(gorevli, "Teslim edilen kargolar",
                                    kargo -> kargo.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI);
                            break;
                        case "8":
                            kargolariListele(gorevli, "Tüm kargolar", kargo -> true);
                            break;
                        case "0":
                            gorevli = null;
                            break;
                        default:
                            cikis.println("Geçersiz seçim.");
                    }
                }
            } catch (IllegalArgumentException | UncheckedIOException hata) {
                cikis.println("İşlem tamamlanamadı. " + hata.getMessage());
            } catch (CancellationException iptal) {
                cikis.println("İşlem iptal edildi.");
            } catch (NoSuchElementException girisBitti) {
                return;
            }
        }
    }

    private String oku(String baslik) {
        cikis.print(baslik + " > ");
        cikis.flush();
        String cevap = giris.nextLine().strip();
        if (cevap.equalsIgnoreCase("/geri")) {
            throw new CancellationException();
        }
        return cevap;
    }

    private boolean onayla(String soru) {
        String cevap = oku(soru + " (E/H)");
        if ("E".equalsIgnoreCase(cevap) || "Evet".equalsIgnoreCase(cevap)) {
            return true;
        }
        cikis.println("İşlem iptal edildi.");
        return false;
    }

    private void musteriEkle(KargoGorevlisi gorevli) {
        String tur = oku("1 Gönderici, 2 Alıcı, 0 Geri");
        if (tur.equals("0")) {
            return;
        }
        if (!tur.equals("1") && !tur.equals("2")) {
            throw new IllegalArgumentException("Müşteri türü geçersiz.");
        }
        String ad = oku("Ad soyad");
        String telefon = oku("Telefon");
        String sehir = oku("Şehir");
        String adres = oku("Adres");

        if (tur.equals("1")) {
            musteriServisi.gondericiEkle(gorevli, ad, telefon, sehir, adres);
            cikis.println("Gönderici kaydedildi.");
        } else {
            musteriServisi.aliciEkle(gorevli, ad, telefon, sehir, adres);
            cikis.println("Alıcı kaydedildi.");
        }
    }

    private void musterileriListele(String baslik, List<? extends Musteri> musteriler) {
        cikis.println(baslik + " (" + musteriler.size() + ")");
        for (Musteri musteri : musteriler) {
            cikis.println("  " + musteri);
        }
    }

    private void kargoOlustur(KargoGorevlisi gorevli) {
        Gonderici gonderici = musteriServisi.gondericiBul(gorevli, oku("Gönderici telefonu"))
                .orElseThrow(() -> new IllegalArgumentException("Önce göndericiyi kaydedin."));
        Alici alici = musteriServisi.aliciBul(gorevli, oku("Alıcı telefonu"))
                .orElseThrow(() -> new IllegalArgumentException("Önce alıcıyı kaydedin."));
        String paket = oku("Paket açıklaması");
        if (paket.isBlank()) {
            throw new IllegalArgumentException("Paket açıklamasını girin.");
        }
        cikis.println(gonderici + " -> " + alici);
        cikis.println("Paket: " + paket);
        if (onayla("Kargo oluşturulsun mu?")) {
            KargoBilgisi kargo = kargoServisi.kargoOlustur(gorevli, gonderici, alici, paket);
            cikis.println("Kargo oluşturuldu. Takip numarası: " + kargo.getTakipNo());
        }
    }

    private void kargolariListele(KargoGorevlisi gorevli, String baslik, Predicate<KargoBilgisi> filtre) {
        int sayi = 0;
        cikis.println(baslik);
        for (KargoBilgisi kargo : kargoServisi.tumKargolar(gorevli)) {
            if (filtre.test(kargo)) {
                ozetGoster(kargo);
                sayi++;
            }
        }
        cikis.println(sayi == 0 ? "Bu listede kargo yok." : "Listelenen kargo sayısı: " + sayi);
    }

    private KargoBilgisi kargoBul() {
        String takipNo = oku("Takip numarası").toUpperCase(Locale.ROOT);
        return kargoServisi.kargoSorgula(takipNo)
                .orElseThrow(() -> new IllegalArgumentException("Kargo bulunamadı."));
    }

    private void ozetGoster(KargoBilgisi kargo) {
        Gonderici gonderici = kargo.getGonderici();
        Alici alici = kargo.getAlici();
        cikis.println("\n" + kargo.getTakipNo() + "    " + kargo.getGuncelDurum().getEtiket());
        cikis.println("Gönderici: " + gonderici.getAd() + " (" + gonderici.getSehir() + ")");
        cikis.println("Alıcı: " + alici.getAd() + " (" + alici.getSehir() + ")");
        cikis.println("Paket: " + kargo.getPaketAciklamasi());
    }

    private void kargoSorgula() {
        KargoBilgisi kargo = kargoBul();
        ozetGoster(kargo);
        cikis.println("Hareket geçmişi");
        for (KargoHareketi hareket : kargo.getHareketGecmisi()) {
            cikis.printf("  %s  %s  %s (%s)%n", hareket.getTarihSaat().format(TARIH),
                    hareket.getDurum().getEtiket(), hareket.getAciklama(), hareket.getIslemYapan());
        }
    }

    private void durumGuncelle(KargoGorevlisi gorevli) {
        KargoBilgisi kargo = kargoBul();
        ozetGoster(kargo);
        KargoDurumu sonraki = kargo.getGuncelDurum().sonrakiDurum();
        if (sonraki == null) {
            cikis.println("Teslim edilmiş kargonun durumu değiştirilemez.");
            return;
        }
        cikis.println("Sonraki durum: " + sonraki.getEtiket());
        String aciklama = oku("Hareket açıklaması");
        if (aciklama.isBlank()) {
            throw new IllegalArgumentException("Hareket açıklamasını girin.");
        }
        if (onayla("Durum güncellensin mi?")) {
            kargoServisi.durumGuncelle(gorevli, kargo.getTakipNo(), sonraki, aciklama);
            cikis.println("Kargo durumu güncellendi. " + sonraki.getEtiket());
        }
    }
}
