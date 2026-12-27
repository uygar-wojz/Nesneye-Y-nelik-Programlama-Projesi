package depo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import log.HareketLogu;
import log.SatirDosyasi;
import model.Alici;
import model.Gonderici;
import model.Kargo;
import model.KargoHareketi;
import model.Metin;

public class DosyaKargoDeposu implements KargoDeposu {
    private static final String AYRAC = "\t";
    private static final int ALAN_SAYISI = 10;
    private final SatirDosyasi dosya;
    private final HareketLogu log;
    private final Map<String, Kargo> kayitlar = new LinkedHashMap<>();

    public DosyaKargoDeposu(Path dosya, HareketLogu log) {
        if (dosya == null) {
            throw new IllegalArgumentException("Dosya boş olamaz.");
        }
        this.dosya = new SatirDosyasi(dosya);

        if (log == null) {
            throw new IllegalArgumentException("Hareket logu boş olamaz.");
        }
        this.log = log;
        kayitlariYukle();
    }

    @Override
    public void kaydet(Kargo kargo) {
        if (kargo == null) {
            throw new IllegalArgumentException("Kaydedilecek kargo boş olamaz.");
        }
        String takipNo = kargo.getTakipNo();
        String anahtar = KargoDeposu.anahtar(takipNo);
        Kargo eski = kayitlar.get(anahtar);
        List<KargoHareketi> yazili = log.oku(takipNo);
        if (eski == null) {
            if (!yazili.isEmpty()) {
                throw new IllegalArgumentException("Bu takip numarası için zaten hareket kaydı var.");
            }
            // İlk hareket yazılamazsa kargo satırı da geri alınır.
            dosya.ekle(satiraCevir(kargo), () -> log.topluEkle(takipNo, kargo.getHareketGecmisi()));
        } else {
            if (!satiraCevir(eski).equals(satiraCevir(kargo))) {
                throw new IllegalArgumentException("Bu takip numarası başka bir kargo için kullanılıyor.");
            }
            dosya.kontrolEt();
            List<KargoHareketi> gecmis = kargo.getHareketGecmisi();
            gecmisiKontrolEt(yazili, gecmis);
            log.topluEkle(takipNo, gecmis.subList(yazili.size(), gecmis.size()));
        }
        kayitlar.put(anahtar, kargo.kopya());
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
        Set<String> teslimEdilenler = new HashSet<>();
        for (Kargo kargo : kayitlar.values()) {
            if (kargo.teslimTamamlandiMi()) {
                teslimEdilenler.add(kargo.getTakipNo());
            }
        }
        if (teslimEdilenler.isEmpty()) {
            return 0;
        }

        // İki dosyada da aynı takip numaralarını temizledikten sonra belleği güncelle.
        dosya.sil(0, teslimEdilenler, () -> log.sil(teslimEdilenler));
        for (String takipNo : teslimEdilenler) {
            kayitlar.remove(KargoDeposu.anahtar(takipNo));
        }
        return teslimEdilenler.size();
    }

    private void gecmisiKontrolEt(List<KargoHareketi> yazili, List<KargoHareketi> yeni) {
        if (yazili.isEmpty() || yeni.size() < yazili.size()) {
            throw new IllegalArgumentException("Kargo hareket geçmişi eksik.");
        }
        for (int i = 0; i < yazili.size(); i++) {
            KargoHareketi onceki = yazili.get(i);
            KargoHareketi hareket = yeni.get(i);
            if (onceki.getDurum() != hareket.getDurum() || onceki.getTalep() != hareket.getTalep()
                    || !onceki.getTarihSaat().equals(hareket.getTarihSaat())
                    || !onceki.getAciklama().equals(hareket.getAciklama())
                    || !onceki.getIslemYapan().equals(hareket.getIslemYapan())) {
                throw new IllegalArgumentException("Kaydedilmiş hareketler değiştirilemez.");
            }
        }
    }

    private void kayitlariYukle() {
        Set<String> takipNolari = new HashSet<>();
        int sira = 0;
        try {
            for (String satir : dosya.oku()) {
                sira++;
                String[] parcalar = satir.split(AYRAC, -1);
                if (parcalar.length < ALAN_SAYISI) {
                    continue;
                }
                if (parcalar.length > ALAN_SAYISI) {
                    throw new IllegalArgumentException("Kargo kaydında fazla alan var.");
                }
                Kargo kargo = kargoyaCevir(parcalar);
                takipNolari.add(kargo.getTakipNo());
                if (kayitlar.putIfAbsent(KargoDeposu.anahtar(kargo.getTakipNo()), kargo) != null) {
                    throw new IllegalArgumentException("Takip numarası birden çok kargoda kullanılmış.");
                }
            }
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException(dosya.dosyaAdi() + ", satır " + sira + ". "
                    + hata.getMessage(), hata);
        } catch (IOException e) {
            throw new UncheckedIOException("Kargo dosyası okunamadı.", e);
        }
        log.kayitlariDogrula(takipNolari);
    }

    private static String satiraCevir(Kargo kargo) {
        Gonderici gonderici = kargo.getGonderici();
        Alici alici = kargo.getAlici();

        return SatirDosyasi.satir(kargo.getTakipNo(), gonderici.getAd(), gonderici.getTelefon(),
                gonderici.getSehir(), gonderici.getAdres(), alici.getAd(), alici.getTelefon(),
                alici.getSehir(), alici.getAdres(), kargo.getPaketAciklamasi());
    }

    private Kargo kargoyaCevir(String[] parcalar) {
        Gonderici gonderici = new Gonderici(parcalar[1], parcalar[2], parcalar[3], parcalar[4]);
        Alici alici = new Alici(parcalar[5], parcalar[6], parcalar[7], parcalar[8]);
        String takipNo = Metin.takipNo(parcalar[0]);
        return new Kargo(takipNo, gonderici, alici, parcalar[9], log.oku(takipNo));
    }
}
