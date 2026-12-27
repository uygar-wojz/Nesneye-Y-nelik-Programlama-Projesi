package arayuz;

import java.io.Console;
import java.io.EOFException;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CancellationException;
import java.util.function.Predicate;
import model.Alici;
import model.AliciTalebi;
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
    private boolean ilkSatir = true;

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
                    cikis.println("\n1  Gönderici olarak kargo sorgula");
                    cikis.println("2  Kargo görevlisi");
                    cikis.println("3  Alıcı olarak kargo sorgula ve talep ver");
                    cikis.println("0  Çıkış");

                    switch (oku("Seçim")) {
                        case "1":
                            kargoSorgula();
                            break;
                        case "2":
                            gorevli = new KargoGorevlisi(oku("Görevlinin adı ve soyadı"));
                            break;
                        case "3":
                            aliciIslemleri();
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
                    cikis.println("9  İade ve iptalleri listele");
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
                            kargolariListele(gorevli, "Aktif kargolar", KargoBilgisi::aktifMi);
                            break;
                        case "5":
                            durumGuncelle(gorevli);
                            break;
                        case "6":
                            kargoSorgula();
                            break;
                        case "7":
                            kargolariListele(gorevli, "Teslim edilen kargolar", KargoBilgisi::teslimTamamlandiMi);
                            break;
                        case "8":
                            kargolariListele(gorevli, "Tüm kargolar", kargo -> true);
                            break;
                        case "9":
                            kargolariListele(gorevli, "İade ve iptaller", KargoBilgisi::iadeVeyaIptalMi);
                            break;
                        case "0":
                            gorevli = null;
                            break;
                        default:
                            cikis.println("Geçersiz seçim.");
                    }
                }
            } catch (CancellationException iptal) {
                cikis.println("İşlem iptal edildi.");
            } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException hata) {
                cikis.println("İşlem tamamlanamadı. " + hata.getMessage());
            } catch (EOFException girisBitti) {
                return;
            } catch (IOException hata) {
                throw new UncheckedIOException(hata.getMessage(), hata);
            }
        }
    }

    private String oku(String baslik) throws IOException {
        cikis.print(baslik + " > ");
        if (cikis.checkError()) {
            throw new IOException("Konsola yazılamadı.");
        }
        // Scanner, okuma hatasında yarım kalan satırı da cevap olarak döndürebilir.
        boolean satirVar;
        try {
            satirVar = giris.hasNextLine();
        } catch (IllegalStateException hata) {
            throw new IOException("Konsol girişi kapalı.", hata);
        }
        if (giris.ioException() != null) {
            throw new IOException("Konsol girişi okunamadı.", giris.ioException());
        }
        if (!satirVar) {
            throw new EOFException();
        }
        String cevap = giris.nextLine();
        // Windows'ta UTF-8 dosyasından yönlendirilen ilk satır BOM ile başlayabilir.
        if (ilkSatir && cevap.startsWith("\uFEFF")) {
            cevap = cevap.substring(1);
        }
        ilkSatir = false;
        cevap = cevap.strip();
        if (cevap.equalsIgnoreCase("/geri")) {
            throw new CancellationException();
        }
        return cevap;
    }

    private boolean onayla(String soru) throws IOException {
        String cevap = oku(soru + " (E/H)");
        if ("E".equalsIgnoreCase(cevap) || "Evet".equalsIgnoreCase(cevap)) {
            return true;
        }
        cikis.println("İşlem iptal edildi.");
        return false;
    }

    private void musteriEkle(KargoGorevlisi gorevli) throws IOException {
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

    private void kargoOlustur(KargoGorevlisi gorevli) throws IOException {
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

    private KargoBilgisi kargoBul() throws IOException {
        return kargoServisi.kargoSorgula(oku("Takip numarası"))
                .orElseThrow(() -> new IllegalArgumentException("Kargo bulunamadı."));
    }

    private void ozetGoster(KargoBilgisi kargo) {
        Gonderici gonderici = kargo.getGonderici();
        Alici alici = kargo.getAlici();
        cikis.println("\n" + kargo.getTakipNo() + "    " + kargo.durumMetni());
        cikis.println("Gönderici: " + gonderici.getAd() + " (" + gonderici.getSehir() + ")");
        cikis.println("Alıcı: " + alici.getAd() + " (" + alici.getSehir() + ")");
        cikis.println("Paket: " + kargo.getPaketAciklamasi());
        if (kargo.getAktifTalep() != null) {
            cikis.println("Alıcı talebi: " + kargo.talepMetni());
        }
    }

    private void kargoSorgula() throws IOException {
        ayrintiGoster(kargoBul());
    }

    private void aliciIslemleri() throws IOException {
        KargoBilgisi kargo = kargoBul();
        ayrintiGoster(kargo);

        List<AliciTalebi> talepler = new ArrayList<>();
        for (AliciTalebi talep : AliciTalebi.values()) {
            if (kargo.talepVerilebilirMi(talep)) {
                talepler.add(talep);
            }
        }
        if (talepler.isEmpty()) {
            cikis.println("Bu kargo için verilebilecek bir talep yok.");
            return;
        }

        cikis.println("Teslimat talebiniz");
        for (int i = 0; i < talepler.size(); i++) {
            cikis.println((i + 1) + "  " + talepler.get(i).getEtiket());
        }
        cikis.println("0  Geri");
        int secim = sayi(oku("Seçim"));
        if (secim == 0) {
            return;
        }
        if (secim < 1 || secim > talepler.size()) {
            throw new IllegalArgumentException("Geçersiz seçim.");
        }

        AliciTalebi talep = talepler.get(secim - 1);
        cikis.println(talep.getBilgi());
        String aciklama = null;
        if (talep == AliciTalebi.GECIKTIR) {
            aciklama = AliciTalebi.gecikmeGunu(sayi(oku("Kaç gün sonra (1-" + AliciTalebi.EN_FAZLA_GECIKME + ")")));
            cikis.println(talep.getAciklamaBasligi() + ": " + aciklama);
        } else if (talep.getAciklamaBasligi() != null) {
            aciklama = oku(talep.getAciklamaBasligi());
        }
        String telefon = oku("Telefonunuzun son 4 hanesi");
        if (onayla("Talep gönderilsin mi?")) {
            kargoServisi.talepOlustur(kargo.getTakipNo(), telefon, talep, aciklama);
            cikis.println("Talebiniz görevliye iletildi.");
        }
    }

    // Sayı olmayan cevap -1 sayılır ve geçersiz seçim olarak reddedilir.
    private static int sayi(String metin) {
        return metin.matches("[0-9]{1,2}") ? Integer.parseInt(metin) : -1;
    }

    private void ayrintiGoster(KargoBilgisi kargo) {
        ozetGoster(kargo);
        cikis.println("Hareket geçmişi");
        for (KargoHareketi hareket : kargo.getHareketGecmisi()) {
            cikis.printf("  %s  %s  %s (%s)%n", hareket.getTarihSaat().format(TARIH),
                    hareket.getBaslik(), hareket.getAciklama(), hareket.getIslemYapan());
        }
    }

    private void durumGuncelle(KargoGorevlisi gorevli) throws IOException {
        KargoBilgisi kargo = kargoBul();
        ozetGoster(kargo);
        KargoDurumu sonraki = kargo.sonrakiDurum();
        if (sonraki == null) {
            cikis.println(kargo.teslimTamamlandiMi() ? "Teslim edilmiş kargonun durumu değiştirilemez."
                    : "Bu kargonun işlemleri tamamlandı.");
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
