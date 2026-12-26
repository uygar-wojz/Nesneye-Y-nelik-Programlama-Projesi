package depo;
import java.util.List;
import java.util.Optional;
import model.Kargo;

public interface KargoDeposu {
    void kaydet(Kargo kargo);

    Optional<Kargo> bul(String takipNo);

    List<Kargo> tumu();

    int teslimEdilenleriTemizle();
}
