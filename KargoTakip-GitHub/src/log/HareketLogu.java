package log;

import java.util.List;
import java.util.Set;

import model.KargoHareketi;

public interface HareketLogu {
    void ekle(String takipNo, KargoHareketi hareket);

    void topluEkle(String takipNo, List<KargoHareketi> hareketler);

    void kayitlariDogrula(Set<String> takipNolari);

    List<KargoHareketi> oku(String takipNo);

    void sil(Set<String> takipNolari);
}
