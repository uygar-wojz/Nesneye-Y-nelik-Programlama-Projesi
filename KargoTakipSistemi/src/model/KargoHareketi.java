package model;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class KargoHareketi {
    private static final DateTimeFormatter BICIM = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final LocalDateTime tarihSaat;
    private final KargoDurumu durum;
    private final String aciklama;
    private final String islemYapan;

    public KargoHareketi(LocalDateTime tarihSaat, KargoDurumu durum, String aciklama,String islemYapan) {
        if (tarihSaat == null) {
            throw new IllegalArgumentException("Hareketin tarih ve saati boş olamaz.");
        }
        this.tarihSaat = tarihSaat;

        if(durum == null){
            throw new IllegalArgumentException("Durum boş olamaz.");
        }
        this.durum = durum;

        if(islemYapan == null || islemYapan.isBlank()){
            throw new IllegalArgumentException("İşlemi yapan boş olamaz.");
        }
        this.islemYapan = islemYapan.strip();

        if(aciklama == null || aciklama.isBlank()){
            throw new IllegalArgumentException("Açıklama boş olamaz.");
        }
        this.aciklama = aciklama.strip();
    }

    public LocalDateTime getTarihSaat() {
        return tarihSaat;
    }

    public KargoDurumu getDurum() {
        return durum;
    }

    public String getAciklama() {
        return aciklama;
    }

    public String getIslemYapan(){
        return islemYapan;
    }

    @Override
    public String toString() {
        return tarihSaat.format(BICIM) + " - " + durum + " - " + aciklama + " (" + islemYapan + ")";
    }
}
