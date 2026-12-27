package depo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.Musteri;

public class BellekMusteriDeposu<T extends Musteri> implements MusteriDeposu<T> {
    private final Map<String, T> kayitlar = new LinkedHashMap<>();

    @Override
    public void kaydet(T musteri) {
        if (musteri == null) {
            throw new IllegalArgumentException("Kaydedilecek müşteri boş olamaz.");
        }
        if (kayitlar.putIfAbsent(musteri.getTelefon(), musteri) != null) {
            throw new IllegalArgumentException("Bu telefonla kayıtlı bir müşteri zaten var.");
        }
    }

    @Override
    public Optional<T> bul(String telefon) {
        return Optional.ofNullable(kayitlar.get(Musteri.telefonuSadelestir(telefon)));
    }

    @Override
    public List<T> tumu() {
        return new ArrayList<>(kayitlar.values());
    }
}
