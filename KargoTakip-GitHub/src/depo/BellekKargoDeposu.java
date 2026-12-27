package depo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.Kargo;

public class BellekKargoDeposu implements KargoDeposu {
    private final Map<String, Kargo> kayitlar = new LinkedHashMap<>();

    @Override
    public void kaydet(Kargo kargo) {
        if (kargo == null) {
            throw new IllegalArgumentException("Kaydedilecek kargo boş olamaz.");
        }
        kayitlar.put(KargoDeposu.anahtar(kargo.getTakipNo()), kargo.kopya());
    }

    @Override
    public Optional<Kargo> bul(String takipNo) {
        return Optional.ofNullable(kayitlar.get(KargoDeposu.anahtar(takipNo))).map(Kargo::kopya);
    }

    @Override
    public List<Kargo> tumu() {
        List<Kargo> sonuc = new ArrayList<>();
        for (Kargo kargo : kayitlar.values()) {
            sonuc.add(kargo.kopya());
        }
        return sonuc;
    }

    @Override
    public int teslimEdilenleriTemizle() {
        int oncekiSayi = kayitlar.size();
        kayitlar.values().removeIf(Kargo::teslimTamamlandiMi);
        return oncekiSayi - kayitlar.size();
    }
}
