package gui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.UncheckedIOException;
import java.time.DateTimeException;
import javax.swing.*;
import model.KargoBilgisi;
import model.KargoGorevlisi;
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

        JTextField takipAlani = new JTextField(22);
        JButton sorgulaButonu = Arayuz.dugme("Kargo Sorgulama", true);
        JTextField adAlani = new JTextField("Şube Görevlisi", 22);
        JButton gorevliButonu = Arayuz.dugme("Kargo Görevlisi", true);
        gorevliButonu.setPreferredSize(sorgulaButonu.getPreferredSize());

        JPanel alanlar = new JPanel(new GridLayout(2, 1, 0, 24));
        alanlar.setBorder(BorderFactory.createEmptyBorder(24, 30, 28, 30));
        alanlar.add(islemAlani("Takip numarası", "Gönderinin durumunu ve hareket geçmişini görüntüleyin.",
                takipAlani, sorgulaButonu));
        alanlar.add(islemAlani("Görevli adı", "Bu ad, oluşturduğunuz kargo ve hareket kayıtlarında görünür.",
                adAlani, gorevliButonu));

        sorgulaButonu.addActionListener(e -> {
            try {
                KargoBilgisi kargo = sistem.getKargoServisi().kargoSorgula(takipAlani.getText())
                        .orElseThrow(() -> new IllegalArgumentException("Bu takip numarasıyla kargo bulunamadı."));
                new KargoSorgulaPenceresi(pencere, kargo).setVisible(true);
            } catch (IllegalArgumentException hata) {
                Arayuz.hata(pencere, hata.getMessage());
            }
            takipAlani.selectAll();
            takipAlani.requestFocusInWindow();
        });

        gorevliButonu.addActionListener(e -> {
            try {
                KargoGorevlisi gorevli = new KargoGorevlisi(adAlani.getText());
                JDialog gorevliPenceresi = new JDialog(pencere, "Kargo Görevlisi", true);
                GorevliPaneli panel = new GorevliPaneli(sistem.getMusteriServisi(), sistem.getKargoServisi(), gorevli);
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
