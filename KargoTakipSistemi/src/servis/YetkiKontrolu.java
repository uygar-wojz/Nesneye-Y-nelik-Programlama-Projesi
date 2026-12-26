package servis;

import model.Kullanici;

final class YetkiKontrolu {
    private YetkiKontrolu() {
    }

    static void kargoYonetimiGerekli(Kullanici islemYapan) {
        if (islemYapan == null || !islemYapan.kargoYonetebilirMi()) {
            throw new IllegalArgumentException("Bu işlem için yetkiniz yok.");
        }
    }
}