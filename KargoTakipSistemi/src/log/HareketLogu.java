package log;

import java.util.List;
import java.util.Set;

import model.KargoHareketi;

public interface HareketLogu {
    void ekle(String takipNo, KargoHareketi hareket);

    List<KargoHareketi> oku(String takipNo);

    void sil(Set<String> takipNolari);
}
