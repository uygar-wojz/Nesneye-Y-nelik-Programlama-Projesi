package gui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import model.KargoBilgisi;
import model.KargoHareketi;

// Gönderici ve alıcı aynı salt okunur ayrıntı ekranını kullanır.
public final class KargoSorgulaPenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public KargoSorgulaPenceresi(Window sahip, KargoBilgisi kargo) {
        super(sahip, "Kargo Sorgulama");

        JPanel panel = Arayuz.govde();
        JPanel ust = new JPanel(new BorderLayout(12, 0));
        ust.add(Arayuz.baslik(kargo.getTakipNo()), BorderLayout.WEST);
        JLabel durum = Arayuz.baslik(kargo.getGuncelDurum().getEtiket());
        durum.setForeground(Arayuz.MINT);
        ust.add(durum, BorderLayout.EAST);
        panel.add(ust, BorderLayout.NORTH);

        JPanel orta = new JPanel(new BorderLayout(0, 14));
        JTextArea ozet = metinAlani();
        ozet.setText("Gönderici: " + kargo.getGonderici().getAd() + "  •  " + kargo.getGonderici().getSehir()
                + "\nAlıcı: " + kargo.getAlici().getAd() + "  •  " + kargo.getAlici().getSehir()
                + "\nPaket: " + kargo.getPaketAciklamasi());
        ozet.setCaretPosition(0);
        JScrollPane ozetAlani = new JScrollPane(ozet);
        ozetAlani.setPreferredSize(new Dimension(580, 103));
        orta.add(ozetAlani, BorderLayout.NORTH);

        JPanel alt = new JPanel(new BorderLayout(0, 8));
        alt.add(Arayuz.baslik("Hareket geçmişi"), BorderLayout.NORTH);

        JTextArea gecmis = metinAlani();
        for (KargoHareketi hareket : kargo.getHareketGecmisi()) {
            gecmis.append(hareket.getTarihSaat().format(TARIH) + "     " + hareket.getDurum().getEtiket()
                    + "     •     " + hareket.getIslemYapan() + "\n" + hareket.getAciklama() + "\n\n");
        }
        gecmis.setCaretPosition(0);
        JScrollPane hareketler = new JScrollPane(gecmis);
        hareketler.setPreferredSize(new Dimension(580, 260));
        alt.add(hareketler, BorderLayout.CENTER);
        orta.add(alt, BorderLayout.CENTER);
        panel.add(orta, BorderLayout.CENTER);

        JButton kapatButonu = Arayuz.dugme("Kapat", false);
        kapatButonu.addActionListener(e -> dispose());
        panel.add(Arayuz.dugmeler(kapatButonu), BorderLayout.SOUTH);
        Arayuz.hazirla(this, panel);
    }

    private JTextArea metinAlani() {
        JTextArea alan = new JTextArea();
        alan.setEditable(false);
        alan.setLineWrap(true);
        alan.setWrapStyleWord(true);
        alan.setMargin(new Insets(11, 14, 11, 14));
        return alan;
    }
}
