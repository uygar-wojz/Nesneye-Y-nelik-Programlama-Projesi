package gui;

import java.awt.*;
import java.io.UncheckedIOException;
import javax.swing.*;
import model.AliciTalebi;
import servis.KargoServisi;

// Seçilen talebin gerektirdiği bilgiyi ve alıcının telefon doğrulamasını alır.
final class TalepPenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    TalepPenceresi(Window sahip, KargoServisi kargoServisi, String takipNo, AliciTalebi talep) {
        super(sahip, "Alıcı Talebi");

        JPanel panel = Arayuz.govde();
        JPanel ust = new JPanel(new BorderLayout(0, 4));
        ust.add(Arayuz.baslik(talep.getEtiket()), BorderLayout.NORTH);
        ust.add(Arayuz.bilgi(talep.getBilgi()), BorderLayout.CENTER);
        panel.add(ust, BorderLayout.NORTH);

        JTextField aciklama = new JTextField(22);
        JComboBox<String> gunler = new JComboBox<>();
        for (int gun = 1; gun <= AliciTalebi.EN_FAZLA_GECIKME; gun++) {
            gunler.addItem(AliciTalebi.gecikmeGunu(gun));
        }
        JTextField telefon = new JTextField(22);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
        if (talep.getAciklamaBasligi() != null) {
            JComponent alan = talep == AliciTalebi.GECIKTIR ? gunler : aciklama;
            form.add(Arayuz.satir(talep.getAciklamaBasligi(), alan));
        }
        form.add(Arayuz.satir("Telefon son 4 hane", telefon));
        panel.add(form, BorderLayout.CENTER);

        JButton vazgec = Arayuz.dugme("Vazgeç", false);
        JButton gonder = Arayuz.dugme("Talebi Gönder", true);
        panel.add(Arayuz.dugmeler(vazgec, gonder), BorderLayout.SOUTH);
        vazgec.addActionListener(e -> dispose());
        gonder.addActionListener(e -> {
            try {
                String not = talep == AliciTalebi.GECIKTIR ? (String) gunler.getSelectedItem() : aciklama.getText();
                kargoServisi.talepOlustur(takipNo, telefon.getText(), talep, not);
                JOptionPane.showMessageDialog(this, "Talebiniz görevliye iletildi.",
                        "Talep kaydedildi", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException hata) {
                Arayuz.hata(this, hata.getMessage());
            }
        });

        getRootPane().setDefaultButton(gonder);
        Arayuz.hazirla(this, panel);
    }
}
