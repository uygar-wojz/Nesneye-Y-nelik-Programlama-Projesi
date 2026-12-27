package model;

public abstract class Kullanici {
    private final String ad;

    protected Kullanici(String ad) {
        this.ad = Metin.zorunlu(ad, "Kullanıcı adı boş olamaz.");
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
