package gui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import model.KargoBilgisi;
import model.KargoHareketi;

// Gönderici, alıcı ve görevli aynı salt okunur ayrıntıyı bu panelde görür.
final class KargoDetayPaneli extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final JLabel takipNo = Arayuz.baslik("");
    private final JLabel durum = Arayuz.baslik("");
    private final JTextArea ozet = Arayuz.metinAlani();
    private final JTextArea gecmis = Arayuz.metinAlani();

    KargoDetayPaneli(KargoBilgisi kargo, int gecmisYuksekligi) {
        super(new BorderLayout(0, 14));

        JPanel ust = new JPanel(new BorderLayout(12, 0));
        ust.add(takipNo, BorderLayout.WEST);
        durum.setForeground(Arayuz.MINT);
        ust.add(durum, BorderLayout.EAST);
        add(ust, BorderLayout.NORTH);

        JPanel orta = new JPanel(new BorderLayout(0, 14));
        JScrollPane ozetAlani = new JScrollPane(ozet);
        ozetAlani.setPreferredSize(new Dimension(580, 103));
        orta.add(ozetAlani, BorderLayout.NORTH);

        JPanel alt = new JPanel(new BorderLayout(0, 8));
        alt.add(Arayuz.baslik("Hareket geçmişi"), BorderLayout.NORTH);
        JScrollPane hareketler = new JScrollPane(gecmis);
        hareketler.setPreferredSize(new Dimension(580, gecmisYuksekligi));
        alt.add(hareketler, BorderLayout.CENTER);
        orta.add(alt, BorderLayout.CENTER);
        add(orta, BorderLayout.CENTER);

        goster(kargo);
    }

    // Alıcı yeni bir talep verdiğinde aynı panel güncel bilgiyle yeniden doldurulur.
    void goster(KargoBilgisi kargo) {
        takipNo.setText(kargo.getTakipNo());
        durum.setText(kargo.durumMetni());

        ozet.setText("Gönderici: " + kargo.getGonderici().getAd() + "  •  " + kargo.getGonderici().getSehir()
                + "\nAlıcı: " + kargo.getAlici().getAd() + "  •  " + kargo.getAlici().getSehir()
                + "\nPaket: " + kargo.getPaketAciklamasi());
        ozet.setCaretPosition(0);

        // En yeni hareket üstte durur, böylece iade gibi son gelişmeler hemen görünür.
        gecmis.setText("");
        List<KargoHareketi> hareketler = kargo.getHareketGecmisi();
        for (int i = hareketler.size() - 1; i >= 0; i--) {
            KargoHareketi hareket = hareketler.get(i);
            gecmis.append(hareket.getTarihSaat().format(TARIH) + "     " + hareket.getBaslik()
                    + "     •     " + hareket.getIslemYapan() + "\n" + hareket.getAciklama() + "\n\n");
        }
        gecmis.setCaretPosition(0);
    }
}
