package model;

public enum KargoDurumu {
    KABUL_EDILDI("Kabul edildi"),
    YOLDA("Yolda"),
    DAGITIMDA("Dağıtımda"),
    TESLIM_EDILDI("Teslim edildi"),
    IADE_SURECINDE("İade sürecinde"),
    IADE_EDILDI("İade edildi"),
    IPTAL_EDILDI("İptal edildi");

    private final String etiket;

    KargoDurumu(String etiket) {
        this.etiket = etiket;
    }

    public String getEtiket() {
        return etiket;
    }

    public KargoDurumu sonrakiDurum() {
        switch (this) {
            case KABUL_EDILDI: return YOLDA;
            case YOLDA: return DAGITIMDA;
            case DAGITIMDA: return TESLIM_EDILDI;
            case IADE_SURECINDE: return IADE_EDILDI;
            default: return null;
        }
    }

    // Alıcı iptal veya iade istediğinde izlenecek yol. Yola çıkmamış kargo doğrudan iptal edilir.
    public KargoDurumu geriDonusDurumu() {
        switch (this) {
            case KABUL_EDILDI: return IPTAL_EDILDI;
            case YOLDA:
            case DAGITIMDA:
            case TESLIM_EDILDI: return IADE_SURECINDE;
            default: return null;
        }
    }
}
