package model;

public abstract class Kullanici {
    private final String ad;

    protected Kullanici(String ad) {
        if (ad == null || ad.isBlank()) {
            throw new IllegalArgumentException("Kullanıcı adı boş olamaz.");
        }
        this.ad = ad.strip();
    }

    public String getAd() {
        return ad;
    }

    public abstract boolean kargoYonetebilirMi();

    @Override
    public String toString() {
        return ad;
    }
}
