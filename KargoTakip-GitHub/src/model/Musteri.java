package model;

public abstract class Musteri extends Kullanici {
    private final String telefon;
    private final String sehir;
    private final String adres;

    protected Musteri(String ad, String telefon, String sehir, String adres) {
        super(ad);
        this.telefon = telefonuSadelestir(telefon);
        this.sehir = Metin.zorunlu(sehir, "Şehir boş olamaz.");
        this.adres = Metin.zorunlu(adres, "Adres boş olamaz.");
    }

    public static String telefonuSadelestir(String telefon) {
        String sade = Metin.zorunlu(telefon, "Telefon boş olamaz.").replace(" ", "");
        if (!sade.matches("\\d{10,11}")) {
            throw new IllegalArgumentException("Telefon 10 ya da 11 haneli bir sayı olmalıdır.");
        }
        return sade;
    }

    public String getTelefon() {
        return telefon;
    }

    public String getSehir() {
        return sehir;
    }

    public String getAdres() {
        return adres;
    }

    @Override
    public boolean kargoYonetebilirMi() {
        return false;
    }

    @Override
    public String toString() {
        return getAd() + " (" + sehir + ", " + telefon + ")";
    }
}
