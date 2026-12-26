package depo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.Kargo;
import model.KargoDurumu;

public class BellekKargoDeposu implements KargoDeposu {
    private final Map<String, Kargo> kayitlar = new LinkedHashMap<>();

    @Override
    public void kaydet(Kargo kargo) {
        if (kargo == null) {
            throw new IllegalArgumentException("Kaydedilecek kargo boş olamaz.");
        }
        kayitlar.put(kargo.getTakipNo(), kargo);
    }

    @Override
    public Optional<Kargo> bul(String takipNo) {
        return Optional.ofNullable(kayitlar.get(takipNo));
    }

    @Override
    public List<Kargo> tumu() {
        return new ArrayList<>(kayitlar.values());
    }

    @Override
    public int teslimEdilenleriTemizle() {
        int oncekiSayi = kayitlar.size();
        kayitlar.values().removeIf(kargo -> kargo.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI);
        return oncekiSayi - kayitlar.size();
    }
}
