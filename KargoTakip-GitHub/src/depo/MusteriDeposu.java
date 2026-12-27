package depo;

import java.util.List;
import java.util.Optional;

import model.Musteri;

public interface MusteriDeposu<T extends Musteri> {
    void kaydet(T musteri);

    Optional<T> bul(String telefon);

    List<T> tumu();
}