package depo;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import model.Kargo;
import model.Metin;

public interface KargoDeposu {
    // Eski takip numaralarını dosyada değiştirmeden harf farkını yok say.
    static String anahtar(String takipNo) {
        return Metin.takipNo(takipNo).toUpperCase(Locale.ROOT);
    }

    void kaydet(Kargo kargo);

    Optional<Kargo> bul(String takipNo);

    List<Kargo> tumu();

    int teslimEdilenleriTemizle();
}
