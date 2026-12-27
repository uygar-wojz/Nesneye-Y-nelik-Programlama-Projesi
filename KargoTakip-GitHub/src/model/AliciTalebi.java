package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// Alıcının kendi ekranından iletebileceği istekler.
public enum AliciTalebi {
    EVDEYIM("Evdeyim", null, "Alıcı adreste, kargo elden teslim edilsin."),
    KOMSUYA_BIRAK("Komşuya bırak", "Komşu adı ve daire", "Kargo yazdığınız komşuya bırakılır."),
    SUBEDEN_ALACAGIM("Şubeden alacağım", null, "Kargo şubede bekletilsin, alıcı gelip alacak."),
    GECIKTIR("Teslimatı geciktir", "Yeni teslim günü", "Kargo seçtiğiniz günde getirilir."),
    IPTAL("İptal et", "İptal nedeni", "Kargo yola çıkmadıysa iptal edilir, çıktıysa göndericiye döner."),
    IADE("İade et", "İade nedeni", "Görevli işleme alınca kargo göndericiye geri yola çıkar.");

    public static final int EN_FAZLA_GECIKME = 7;
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final String etiket;
    private final String aciklamaBasligi;
    private final String bilgi;

    AliciTalebi(String etiket, String aciklamaBasligi, String bilgi) {
        this.etiket = etiket;
        this.aciklamaBasligi = aciklamaBasligi;
        this.bilgi = bilgi;
    }

    public String getEtiket() {
        return etiket;
    }

    // Alıcının ayrıca bir şey yazması gerekmiyorsa null döner.
    public String getAciklamaBasligi() {
        return aciklamaBasligi;
    }

    public String getBilgi() {
        return bilgi;
    }

    public boolean geriDonusMu() {
        return this == IPTAL || this == IADE;
    }

    public String getBeklemeMetni() {
        return this == IADE ? "İade talep edildi" : "İptal talep edildi";
    }

    // İade teslimden sonra, diğer talepler teslimden önce verilebilir.
    public boolean uygunMu(KargoDurumu durum) {
        if (this == IADE) {
            return durum == KargoDurumu.TESLIM_EDILDI;
        }
        return durum == KargoDurumu.KABUL_EDILDI || durum == KargoDurumu.YOLDA || durum == KargoDurumu.DAGITIMDA;
    }

    public static String gecikmeGunu(int gunSonra) {
        if (gunSonra < 1 || gunSonra > EN_FAZLA_GECIKME) {
            throw new IllegalArgumentException("Teslimat 1 ile " + EN_FAZLA_GECIKME + " gün arasında geciktirilebilir.");
        }
        return LocalDate.now().plusDays(gunSonra).format(TARIH);
    }
}