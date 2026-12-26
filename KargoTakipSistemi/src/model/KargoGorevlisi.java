package model;

public class KargoGorevlisi extends Kullanici {
    public KargoGorevlisi(String ad) {
        super(ad);
    }

    @Override
    public boolean kargoYonetebilirMi() {
        return true;
    }

    @Override
    public String toString() {
        return getAd() + " (Görevli)";
    }
}
