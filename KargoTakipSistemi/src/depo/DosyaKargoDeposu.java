package depo;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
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
import model.KargoDurumu;
import model.KargoHareketi;

public class DosyaKargoDeposu implements KargoDeposu {
    private static final String AYRAC = "\t";
    private static final int ALAN_SAYISI = 10;
    private final Path dosya;
    private final HareketLogu log;
    private final Map<String, Kargo> kayitlar = new LinkedHashMap<>();

    public DosyaKargoDeposu(Path dosya, HareketLogu log) {
        if (dosya == null) {
            throw new IllegalArgumentException("Dosya boş olamaz.");
        }
        this.dosya = dosya;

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
        Kargo eski = kayitlar.get(takipNo);
        List<KargoHareketi> yazili = log.oku(takipNo);
        if (eski == null) {
            if (!yazili.isEmpty()) {
                throw new IllegalArgumentException("Bu takip numarası için zaten hareket kaydı var.");
            }
            // İlk hareket yazılamazsa kargo satırı da geri alınır.
            SatirDosyasi.ekle(dosya, satiraCevir(kargo), () -> yeniHareketleriYaz(kargo, 0));
        } else {
            if (!satiraCevir(eski).equals(satiraCevir(kargo))) {
                throw new IllegalArgumentException("Bu takip numarası başka bir kargo için kullanılıyor.");
            }
            gecmisiKontrolEt(yazili, kargo.getHareketGecmisi());
            yeniHareketleriYaz(kargo, yazili.size());
        }
        kayitlar.put(takipNo, kargo);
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
        Set<String> teslimEdilenler = new HashSet<>();
        for (Kargo kargo : kayitlar.values()) {
            if (kargo.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI) {
                teslimEdilenler.add(kargo.getTakipNo());
            }
        }
        if (teslimEdilenler.isEmpty()) {
            return 0;
        }

        // İki dosyada da aynı takip numaralarını temizledikten sonra belleği güncelle.
        SatirDosyasi.sil(dosya, 0, teslimEdilenler, () -> log.sil(teslimEdilenler));
        kayitlar.keySet().removeAll(teslimEdilenler);
        return teslimEdilenler.size();
    }

    private void gecmisiKontrolEt(List<KargoHareketi> yazili, List<KargoHareketi> yeni) {
        if (yazili.isEmpty() || yeni.size() < yazili.size()) {
            throw new IllegalArgumentException("Kargo hareket geçmişi eksik.");
        }
        for (int i = 0; i < yazili.size(); i++) {
            KargoHareketi onceki = yazili.get(i);
            KargoHareketi hareket = yeni.get(i);
            if (onceki.getDurum() != hareket.getDurum()
                    || !onceki.getTarihSaat().equals(hareket.getTarihSaat())
                    || !onceki.getAciklama().equals(hareket.getAciklama())
                    || !onceki.getIslemYapan().equals(hareket.getIslemYapan())) {
                throw new IllegalArgumentException("Kaydedilmiş hareketler değiştirilemez.");
            }
        }
    }

    private void yeniHareketleriYaz(Kargo kargo, int yaziliSayisi) {
        List<KargoHareketi> gecmis = kargo.getHareketGecmisi();
        for (int i = yaziliSayisi; i < gecmis.size(); i++) {
            log.ekle(kargo.getTakipNo(), gecmis.get(i));
        }
    }

    private void kayitlariYukle() {
        if (Files.notExists(dosya)) {
            return;
        }
        int sira = 0;
        try {
            for (String satir : Files.readAllLines(dosya, StandardCharsets.UTF_8)) {
                sira++;
                String[] parcalar = satir.split(AYRAC, -1);
                if (parcalar.length < ALAN_SAYISI) {
                    continue;
                }
                if (parcalar.length > ALAN_SAYISI) {
                    throw new IllegalArgumentException("Kargo kaydında fazla alan var.");
                }
                Kargo kargo = kargoyaCevir(parcalar);
                if (kayitlar.putIfAbsent(kargo.getTakipNo(), kargo) != null) {
                    throw new IllegalArgumentException("Takip numarası birden çok kargoda kullanılmış.");
                }
            }
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException(dosya.getFileName() + ", satır " + sira + ". "
                    + hata.getMessage(), hata);
        } catch (IOException e) {
            throw new UncheckedIOException("Kargo dosyası okunamadı.", e);
        }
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
        List<KargoHareketi> gecmis = log.oku(parcalar[0]);

        return new Kargo(parcalar[0], gonderici, alici, parcalar[9], gecmis);
    }
}
