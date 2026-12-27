package gui;

import java.awt.*;
import javax.swing.*;
import model.KargoGorevlisi;
import servis.KargoServisi;
import servis.MusteriServisi;

public final class GorevliPaneli extends JPanel {
    private static final long serialVersionUID = 1L;

    public GorevliPaneli(MusteriServisi musteriServisi, KargoServisi kargoServisi, KargoGorevlisi gorevli) {
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel ust = new JPanel(new BorderLayout(0, 4));
        ust.add(Arayuz.baslik("Görevli Paneli"), BorderLayout.NORTH);
        JTextField ad = new JTextField(gorevli.getAd(), 26);
        ad.setEditable(false);
        ad.setBorder(null);
        ad.setBackground(Arayuz.ZEMIN);
        ad.setForeground(Arayuz.SOLUK);
        ad.setCaretPosition(0);
        ust.add(ad, BorderLayout.CENTER);
        add(ust, BorderLayout.NORTH);

        JButton musteriEkleButonu = Arayuz.dugme("Müşteri Ekle", false);
        JButton kargoOlusturButonu = Arayuz.dugme("Kargo Oluştur", true);
        JButton kargoListeleButonu = Arayuz.dugme("Kargoları Listele", false);
        JButton durumGuncelleButonu = Arayuz.dugme("Kargo Durumu Güncelle", false);
        JButton geriButonu = Arayuz.dugme("Ana Menü", false);

        JPanel islemler = new JPanel(new GridLayout(4, 1, 0, 10));
        islemler.add(musteriEkleButonu);
        islemler.add(kargoOlusturButonu);
        islemler.add(kargoListeleButonu);
        islemler.add(durumGuncelleButonu);
        add(islemler, BorderLayout.CENTER);
        add(Arayuz.dugmeler(geriButonu), BorderLayout.SOUTH);

        musteriEkleButonu.addActionListener(e -> {
            Window sahip = SwingUtilities.getWindowAncestor(this);
            new MusteriEklePenceresi(sahip, musteriServisi, gorevli).setVisible(true);
        });

        kargoOlusturButonu.addActionListener(e -> {
            Window sahip = SwingUtilities.getWindowAncestor(this);
            new KargoOlusturPenceresi(sahip, musteriServisi, kargoServisi, gorevli).setVisible(true);
        });

        kargoListeleButonu.addActionListener(e -> {
            Window sahip = SwingUtilities.getWindowAncestor(this);
            new KargoListelePenceresi(sahip, kargoServisi, gorevli).setVisible(true);
        });

        durumGuncelleButonu.addActionListener(e -> {
            Window sahip = SwingUtilities.getWindowAncestor(this);
            new DurumGuncellePenceresi(sahip, kargoServisi, gorevli, null).setVisible(true);
        });

        geriButonu.addActionListener(e -> SwingUtilities.getWindowAncestor(this).dispose());
    }
}
