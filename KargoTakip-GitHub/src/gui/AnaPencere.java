package gui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.UncheckedIOException;
import java.time.DateTimeException;
import java.util.function.Function;
import javax.swing.*;
import model.KargoBilgisi;
import model.KargoGorevlisi;
import servis.KargoServisi;
import servis.UygulamaServisleri;

public class AnaPencere {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AnaPencere::pencereyiGoster);
    }

    private static void pencereyiGoster() {
        Arayuz.ayarla();
        UygulamaServisleri sistem;
        try {
            sistem = new UygulamaServisleri();
        } catch (UncheckedIOException | IllegalArgumentException | IllegalStateException | DateTimeException hata) {
            Arayuz.hata(null, hata.getMessage());
            return;
        }

        JFrame pencere = new JFrame("Kargo Takip");
        pencere.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pencere.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent olay) {
                sistem.close();
            }
        });

        JPanel ust = new JPanel(new BorderLayout());
        ust.setBackground(Arayuz.UST_BANT);
        ust.setBorder(BorderFactory.createEmptyBorder(25, 30, 26, 30));
        JLabel baslik = Arayuz.baslik("Kargo Takip ve Yönetim Sistemi");
        baslik.setFont(baslik.getFont().deriveFont(25f));
        baslik.setForeground(Color.WHITE);
        ust.add(baslik);

        JTextField gondericiAlani = new JTextField(22);
        JButton gondericiButonu = Arayuz.dugme("Gönderici Girişi", true);
        JTextField aliciAlani = new JTextField(22);
        JButton aliciButonu = Arayuz.dugme("Alıcı Girişi", true);
        JTextField adAlani = new JTextField("Şube Görevlisi", 22);
        JButton gorevliButonu = Arayuz.dugme("Görevli Girişi", true);
        // Üç giriş düğmesi aynı boyda dursun.
        Dimension boyut = gondericiButonu.getPreferredSize();
        for (JButton dugme : new JButton[] {gondericiButonu, aliciButonu, gorevliButonu}) {
            dugme.setPreferredSize(boyut);
        }

        JPanel alanlar = new JPanel(new GridLayout(3, 1, 0, 24));
        alanlar.setBorder(BorderFactory.createEmptyBorder(24, 30, 28, 30));
        alanlar.add(islemAlani("Gönderici", "Takip numarasını yazın, gönderinizin durumunu ve geçmişini görün.",
                gondericiAlani, gondericiButonu));
        alanlar.add(islemAlani("Alıcı", "Takip numarasını yazın, kargonuzu izleyin ve teslimat talebi verin.",
                aliciAlani, aliciButonu));
        alanlar.add(islemAlani("Kargo görevlisi", "Adınız, oluşturduğunuz kargo ve hareket kayıtlarında görünür.",
                adAlani, gorevliButonu));

        KargoServisi kargoServisi = sistem.getKargoServisi();
        gondericiButonu.addActionListener(e -> kargoAc(pencere, kargoServisi, gondericiAlani,
                kargo -> new KargoSorgulaPenceresi(pencere, kargo)));
        aliciButonu.addActionListener(e -> kargoAc(pencere, kargoServisi, aliciAlani,
                kargo -> new AliciPenceresi(pencere, kargoServisi, kargo)));

        gorevliButonu.addActionListener(e -> {
            try {
                KargoGorevlisi gorevli = new KargoGorevlisi(adAlani.getText());
                JDialog gorevliPenceresi = new JDialog(pencere, "Kargo Görevlisi", true);
                GorevliPaneli panel = new GorevliPaneli(sistem.getMusteriServisi(), kargoServisi, gorevli);
                Arayuz.hazirla(gorevliPenceresi, panel);
                gorevliPenceresi.setVisible(true);
            } catch (IllegalArgumentException hata) {
                Arayuz.hata(pencere, "Görevli adını girin.");
                adAlani.requestFocusInWindow();
            }
        });

        pencere.add(ust, BorderLayout.NORTH);
        pencere.add(alanlar, BorderLayout.CENTER);
        pencere.pack();
        pencere.setMinimumSize(pencere.getSize());
        pencere.setLocationRelativeTo(null);
        pencere.setVisible(true);
    }

    // İki rol de takip numarasıyla girer. Yalnızca açılacak pencere farklıdır.
    private static void kargoAc(JFrame pencere, KargoServisi kargoServisi, JTextField takipAlani,
            Function<KargoBilgisi, JDialog> ekran) {
        try {
            KargoBilgisi kargo = kargoServisi.kargoSorgula(takipAlani.getText())
                    .orElseThrow(() -> new IllegalArgumentException("Bu takip numarasıyla kargo bulunamadı."));
            ekran.apply(kargo).setVisible(true);
        } catch (IllegalArgumentException hata) {
            Arayuz.hata(pencere, hata.getMessage());
        }
        takipAlani.selectAll();
        takipAlani.requestFocusInWindow();
    }

    private static JPanel islemAlani(String ad, String aciklama, JTextField alan, JButton dugme) {
        JPanel panel = new JPanel(new BorderLayout(12, 8));
        JLabel baslik = Arayuz.baslik(ad);
        baslik.setLabelFor(alan);
        panel.add(baslik, BorderLayout.NORTH);
        panel.add(alan, BorderLayout.CENTER);
        panel.add(dugme, BorderLayout.EAST);
        panel.add(Arayuz.bilgi(aciklama), BorderLayout.SOUTH);
        alan.addActionListener(e -> dugme.doClick());
        return panel;
    }
}
