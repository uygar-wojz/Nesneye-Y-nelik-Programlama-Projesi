package model;

public enum KargoDurumu {
    KABUL_EDILDI("Kabul edildi"),
    YOLDA("Yolda"),
    DAGITIMDA("Dağıtımda"),
    TESLIM_EDILDI("Teslim edildi");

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
            default: return null;
        }
    }

    public boolean gecebilirMi(KargoDurumu yeni) {
        return yeni != null && yeni == sonrakiDurum();
    }
}
