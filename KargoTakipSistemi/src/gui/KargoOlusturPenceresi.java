package gui;

import java.awt.*;
import java.io.UncheckedIOException;
import java.util.List;
import javax.swing.*;
import model.Alici;
import model.Gonderici;
import model.KargoBilgisi;
import model.KargoGorevlisi;
import model.Musteri;
import servis.KargoServisi;
import servis.MusteriServisi;

public final class KargoOlusturPenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    public KargoOlusturPenceresi(Window sahip, MusteriServisi musteriServisi,
            KargoServisi kargoServisi, KargoGorevlisi gorevli) {
        super(sahip, "Kargo Oluştur");

        JPanel panel = Arayuz.govde();
        JPanel ust = new JPanel(new BorderLayout(0, 4));
        ust.add(Arayuz.baslik("Yeni gönderi"), BorderLayout.NORTH);
        ust.add(Arayuz.bilgi("Kayıtlı bir kişi seçin veya telefon numarasını yazın."), BorderLayout.CENTER);
        panel.add(ust, BorderLayout.NORTH);

        JComboBox<Musteri> gondericiTel = musteriKutusu(musteriServisi.tumGondericiler(gorevli));
        JComboBox<Musteri> aliciTel = musteriKutusu(musteriServisi.tumAlicilar(gorevli));
        JTextField paketAlani = new JTextField(22);

        JPanel form = new JPanel(new GridLayout(3, 1, 0, 12));
        form.add(Arayuz.satir("Gönderici", gondericiTel));
        form.add(Arayuz.satir("Alıcı", aliciTel));
        form.add(Arayuz.satir("Paket açıklaması", paketAlani));
        panel.add(form, BorderLayout.CENTER);

        JButton iptalButonu = Arayuz.dugme("İptal", false);
        JButton olusturButonu = Arayuz.dugme("Kargo Oluştur", true);
        panel.add(Arayuz.dugmeler(iptalButonu, olusturButonu), BorderLayout.SOUTH);
        iptalButonu.addActionListener(e -> dispose());

        olusturButonu.addActionListener(e -> {
            try {
                Gonderici gonderici = musteriServisi.gondericiBul(gorevli, telefon(gondericiTel))
                        .orElseThrow(() -> new IllegalArgumentException("Önce göndericiyi Müşteri Ekle ekranından kaydedin."));
                Alici alici = musteriServisi.aliciBul(gorevli, telefon(aliciTel))
                        .orElseThrow(() -> new IllegalArgumentException("Önce alıcıyı Müşteri Ekle ekranından kaydedin."));
                String paket = paketAlani.getText().strip();
                if (paket.isBlank()) {
                    throw new IllegalArgumentException("Paket açıklamasını girin.");
                }

                String ozet = "Gönderici: " + gonderici + "\nAlıcı: " + alici
                        + "\nPaket: " + paket + "\n\nKargo oluşturulsun mu?";
                int secim = JOptionPane.showConfirmDialog(this, ozet, "Bilgileri kontrol edin",
                        JOptionPane.YES_NO_OPTION);
                if (secim != JOptionPane.YES_OPTION) {
                    return;
                }

                KargoBilgisi kargo = kargoServisi.kargoOlustur(gorevli, gonderici, alici, paket);
                JTextField numara = new JTextField(kargo.getTakipNo());
                numara.setEditable(false);
                numara.selectAll();
                JOptionPane.showMessageDialog(this, new Object[] {"Kargo kabul edildi. Takip numarası", numara},
                        "Kargo oluşturuldu", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (IllegalArgumentException | UncheckedIOException hata) {
                Arayuz.hata(this, hata.getMessage());
            }
        });

        Arayuz.hazirla(this, panel);
    }

    private JComboBox<Musteri> musteriKutusu(List<? extends Musteri> musteriler) {
        JComboBox<Musteri> kutu = new JComboBox<>();
        for (Musteri musteri : musteriler) {
            kutu.addItem(musteri);
        }
        kutu.setEditable(true);
        kutu.setSelectedIndex(-1);
        kutu.setPreferredSize(new Dimension(345, 36));
        return kutu;
    }

    private String telefon(JComboBox<Musteri> kutu) {
        Object secim = kutu.getEditor().getItem();
        if (secim instanceof Musteri) {
            return ((Musteri) secim).getTelefon();
        }
        return secim == null ? "" : secim.toString();
    }
}
