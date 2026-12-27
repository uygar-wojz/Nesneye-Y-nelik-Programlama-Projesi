package servis;

import model.Alici;
import model.Kullanici;

final class YetkiKontrolu {
    private YetkiKontrolu() {
    }

    static void kargoYonetimiGerekli(Kullanici islemYapan) {
        if (islemYapan == null || !islemYapan.kargoYonetebilirMi()) {
            throw new IllegalArgumentException("Bu işlem için yetkiniz yok.");
        }
    }

    // Takip numarasını gönderici de bilir. Talebi gerçekten alıcının verdiği telefonla doğrulanır.
    static void aliciGerekli(Alici alici, String telefonSonDort) {
        String girilen = telefonSonDort == null ? "" : telefonSonDort.strip();
        if (!girilen.matches("[0-9]{4}") || !alici.getTelefon().endsWith(girilen)) {
            throw new IllegalArgumentException("Alıcı telefonunun son 4 hanesi eşleşmiyor.");
        }
    }
}