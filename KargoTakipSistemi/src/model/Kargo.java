package model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Kargo implements KargoBilgisi {
    private final String takipNo;
    private final Gonderici gonderici;
    private final Alici alici;
    private final String paketAciklamasi;
    private final List<KargoHareketi> hareketGecmisi;

    public Kargo(String takipNo,Gonderici gonderici,Alici alici, String paketAciklamasi,List<KargoHareketi> hareketGecmisi) {
        if(takipNo == null || takipNo.isBlank()){
            throw new IllegalArgumentException("Takip Numarası boş olamaz.");
        }
        this.takipNo = takipNo.strip();

        if(gonderici == null){
            throw new IllegalArgumentException("Gönderici boş olamaz.");
        }
        this.gonderici = gonderici;

        if(alici == null){
            throw new IllegalArgumentException("Alıcı boş olamaz.");
        }
        this.alici = alici;

        if(paketAciklamasi == null || paketAciklamasi.isBlank()){
            throw new IllegalArgumentException("Paket Açıklaması boş olamaz.");
        }
        this.paketAciklamasi = paketAciklamasi.strip();

        if (hareketGecmisi == null) {
            throw new IllegalArgumentException("Kargonun en az bir hareketi olmalıdır.");
        }
        this.hareketGecmisi = new ArrayList<>(hareketGecmisi);
        hareketGecmisiniDogrula(this.hareketGecmisi);
    }

    private static void hareketGecmisiniDogrula(List<KargoHareketi> hareketler) {
        if (hareketler.isEmpty()) {
            throw new IllegalArgumentException("Kargonun en az bir hareketi olmalıdır.");
        }
        for (KargoHareketi hareket : hareketler) {
            if (hareket == null) {
                throw new IllegalArgumentException("Hareket geçmişinde boş hareket olamaz.");
            }
        }
        if (hareketler.get(0).getDurum() != KargoDurumu.KABUL_EDILDI) {
            throw new IllegalArgumentException("Kargonun ilk hareketi KABUL_EDILDI olmalıdır.");
        }
        for (int i = 1; i < hareketler.size(); i++) {
            gecisKontrolEt(hareketler.get(i - 1), hareketler.get(i));
        }
    }

    private static void gecisKontrolEt(KargoHareketi onceki, KargoHareketi yeni) {
        KargoDurumu mevcut = onceki.getDurum();
        KargoDurumu yeniDurum = yeni.getDurum();

        if(!mevcut.gecebilirMi(yeniDurum)){
            throw new IllegalArgumentException(mevcut + " durumundan " + yeniDurum + " durumuna geçilemez.");
        }
        if (yeni.getTarihSaat().isBefore(onceki.getTarihSaat())) {
            throw new IllegalArgumentException("Yeni hareketin tarihi önceki hareketten önce olamaz.");
        }
    }

    @Override
    public String getTakipNo() {
        return takipNo;
    }

    @Override
    public Gonderici getGonderici(){
        return gonderici;
    }

    @Override
    public Alici getAlici(){
        return alici;
    }

    @Override
    public String getPaketAciklamasi() {
        return paketAciklamasi;
    }

    @Override
    public List<KargoHareketi> getHareketGecmisi() {
        return Collections.unmodifiableList(hareketGecmisi);
    }

    @Override
    public KargoDurumu getGuncelDurum() {
        return sonHareket().getDurum();
    }

    public void hareketEkle(KargoHareketi hareket) {
        if (hareket == null) {
            throw new IllegalArgumentException("Eklenecek hareket boş olamaz.");
        }
        gecisKontrolEt(sonHareket(), hareket);
        hareketGecmisi.add(hareket);
    }

    private KargoHareketi sonHareket() {
        return hareketGecmisi.get(hareketGecmisi.size() - 1);
    }

    @Override
    public String toString() {
        return takipNo + " - " + paketAciklamasi + " [" + getGuncelDurum() + "]";
    }
}