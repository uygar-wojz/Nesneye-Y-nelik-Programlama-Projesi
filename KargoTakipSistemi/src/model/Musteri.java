package model;

public abstract class Musteri extends Kullanici {
    private final String telefon;
    private final String sehir;
    private final String adres;

    protected Musteri(String ad, String telefon, String sehir, String adres) {
        super(ad);
        this.telefon = telefonuSadelestir(telefon);
        this.sehir = bosOlamaz(sehir, "Şehir boş olamaz.");
        this.adres = bosOlamaz(adres, "Adres boş olamaz.");
    }

    public static String telefonuSadelestir(String telefon) {
        if (telefon == null || telefon.isBlank()) {
            throw new IllegalArgumentException("Telefon boş olamaz.");
        }
        String sade = telefon.replaceAll("\\s", "");
        if (!sade.matches("\\d{10,11}")) {
            throw new IllegalArgumentException("Telefon 10 ya da 11 haneli bir sayı olmalıdır.");
        }
        return sade;
    }

    private static String bosOlamaz(String deger, String mesaj) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(mesaj);
        }
        return deger.strip();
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