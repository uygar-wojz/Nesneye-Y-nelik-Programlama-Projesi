package gui;

import java.awt.*;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;
import model.AliciTalebi;
import model.KargoBilgisi;
import servis.KargoServisi;

// Alıcı kargosunu izler ve teslimatla ilgili isteğini görevliye iletir.
public final class AliciPenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    private final transient KargoServisi kargoServisi;
    private final KargoDetayPaneli detay;
    private final JLabel bilgi = Arayuz.bilgi("");
    private final EnumMap<AliciTalebi, JButton> dugmeler = new EnumMap<>(AliciTalebi.class);

    public AliciPenceresi(Window sahip, KargoServisi kargoServisi, KargoBilgisi kargo) {
        super(sahip, "Alıcı Ekranı");
        this.kargoServisi = kargoServisi;

        JPanel panel = Arayuz.govde();
        detay = new KargoDetayPaneli(kargo, 170);
        panel.add(detay, BorderLayout.CENTER);

        // Her talep türü için bir düğme. Enum'a yeni talep eklenince burada da görünür.
        JPanel talepler = new JPanel(new GridLayout(0, 3, 8, 8));
        for (AliciTalebi talep : AliciTalebi.values()) {
            JButton dugme = talep.geriDonusMu() ? Arayuz.uyariDugmesi(talep.getEtiket())
                    : Arayuz.dugme(talep.getEtiket(), false);
            dugme.addActionListener(e -> talepAc(kargo.getTakipNo(), talep));
            dugmeler.put(talep, dugme);
            talepler.add(dugme);
        }

        JButton kapat = Arayuz.dugme("Kapat", false);
        kapat.addActionListener(e -> dispose());

        JPanel ust = new JPanel(new BorderLayout(0, 4));
        ust.add(Arayuz.baslik("Teslimat talebiniz"), BorderLayout.NORTH);
        bilgi.setPreferredSize(new Dimension(580, 22));
        Arayuz.duzMetin(bilgi);
        ust.add(bilgi, BorderLayout.CENTER);

        JPanel alt = new JPanel(new BorderLayout(0, 12));
        alt.add(ust, BorderLayout.NORTH);
        alt.add(talepler, BorderLayout.CENTER);
        alt.add(Arayuz.dugmeler(kapat), BorderLayout.SOUTH);
        panel.add(alt, BorderLayout.SOUTH);

        goster(kargo);
        Arayuz.hazirla(this, panel);
    }

    private void talepAc(String takipNo, AliciTalebi talep) {
        new TalepPenceresi(this, kargoServisi, takipNo, talep).setVisible(true);
        // Vazgeçilse de kaydedilse de ekranda depodaki son durum gösterilir.
        kargoServisi.kargoSorgula(takipNo).ifPresent(this::goster);
    }

    private void goster(KargoBilgisi kargo) {
        detay.goster(kargo);
        boolean talepVerilebilir = false;
        for (Map.Entry<AliciTalebi, JButton> satir : dugmeler.entrySet()) {
            boolean uygun = kargo.talepVerilebilirMi(satir.getKey());
            satir.getValue().setEnabled(uygun);
            talepVerilebilir |= uygun;
        }

        if (kargo.geriDonusTalebiVarMi()) {
            bilgi.setText(kargo.durumMetni() + ". Görevlinin işleme alması bekleniyor.");
        } else if (kargo.getAktifTalep() != null) {
            bilgi.setText("Geçerli talebiniz: " + kargo.talepMetni());
        } else {
            bilgi.setText(talepVerilebilir ? "Yapmak istediğiniz işlemi seçin."
                    : "Bu kargo için verilebilecek bir talep yok.");
        }
    }
}
