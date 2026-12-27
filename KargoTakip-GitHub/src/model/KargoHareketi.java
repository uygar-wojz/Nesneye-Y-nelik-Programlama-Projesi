package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class KargoHareketi {
    private static final DateTimeFormatter BICIM = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final LocalDateTime tarihSaat;
    private final KargoDurumu durum;
    private final String aciklama;
    private final String islemYapan;
    private final AliciTalebi talep;

    public KargoHareketi(LocalDateTime tarihSaat, KargoDurumu durum, String aciklama, String islemYapan) {
        this(tarihSaat, durum, aciklama, islemYapan, null);
    }

    // Talep doluysa bu kayıt durumu değiştirmez, alıcının isteğini geçmişe ekler.
    public KargoHareketi(LocalDateTime tarihSaat, KargoDurumu durum, String aciklama, String islemYapan,
            AliciTalebi talep) {
        if (tarihSaat == null) {
            throw new IllegalArgumentException("Hareketin tarih ve saati boş olamaz.");
        }
        this.tarihSaat = tarihSaat;

        if (durum == null) {
            throw new IllegalArgumentException("Durum boş olamaz.");
        }
        this.durum = durum;

        this.islemYapan = Metin.zorunlu(islemYapan, "İşlemi yapan boş olamaz.");
        this.aciklama = Metin.zorunlu(aciklama, "Açıklama boş olamaz.");
        this.talep = talep;
    }

    public LocalDateTime getTarihSaat() {
        return tarihSaat;
    }

    public KargoDurumu getDurum() {
        return durum;
    }

    // Alıcı talebi değilse null döner.
    public AliciTalebi getTalep() {
        return talep;
    }

    public String getBaslik() {
        return talep == null ? durum.getEtiket() : "Alıcı talebi: " + talep.getEtiket();
    }

    public String getAciklama() {
        return aciklama;
    }

    public String getIslemYapan() {
        return islemYapan;
    }

    @Override
    public String toString() {
        return tarihSaat.format(BICIM) + " - " + getBaslik() + " - " + aciklama + " (" + islemYapan + ")";
    }
}
