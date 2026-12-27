package gui;

import java.awt.*;
import javax.swing.*;
import model.KargoBilgisi;

// Göndericinin ekranı. Görevli de listeden aynı ayrıntıyı açar. Yalnız bilgi gösterir.
public final class KargoSorgulaPenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    public KargoSorgulaPenceresi(Window sahip, KargoBilgisi kargo) {
        super(sahip, "Kargo Sorgulama");

        JPanel panel = Arayuz.govde();
        panel.add(new KargoDetayPaneli(kargo, 260), BorderLayout.CENTER);

        JButton kapatButonu = Arayuz.dugme("Kapat", false);
        kapatButonu.addActionListener(e -> dispose());
        panel.add(Arayuz.dugmeler(kapatButonu), BorderLayout.SOUTH);
        Arayuz.hazirla(this, panel);
    }
}
