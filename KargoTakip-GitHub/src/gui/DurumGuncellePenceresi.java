package gui;

import java.awt.*;
import java.io.UncheckedIOException;
import javax.swing.*;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import servis.KargoServisi;

public final class DurumGuncellePenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    private final transient KargoServisi kargoServisi;
    private final transient KargoGorevlisi gorevli;
    private final JComboBox<String> takipKutusu = new JComboBox<>();
    private final JTextArea alici = Arayuz.metinAlani();
    private final JTextArea talep = Arayuz.metinAlani();
    private final JLabel simdiki = new JLabel();
    private final JLabel sonraki = new JLabel();
    private final JTextField aciklama = new JTextField(23);
    private final JButton kaydet = Arayuz.dugme("Durumu Güncelle", true);

    public DurumGuncellePenceresi(Window sahip, KargoServisi kargoServisi,
            KargoGorevlisi gorevli, String takipNo) {
        super(sahip, "Kargo Durumu Güncelle");
        this.kargoServisi = kargoServisi;
        this.gorevli = gorevli;

        JPanel panel = Arayuz.govde();
        panel.add(Arayuz.baslik("Kargo hareketi"), BorderLayout.NORTH);

        for (KargoBilgisi kargo : kargoServisi.tumKargolar(gorevli)) {
            if (kargo.aktifMi()) {
                takipKutusu.addItem(kargo.getTakipNo());
            }
        }
        if (takipNo != null) {
            takipKutusu.setSelectedItem(takipNo);
            takipKutusu.setEnabled(false);
        }

        JPanel form = new JPanel(new GridLayout(6, 1, 0, 8));
        takipKutusu.setPreferredSize(new Dimension(325, 36));
        form.add(Arayuz.satir("Takip numarası", takipKutusu));
        form.add(Arayuz.satir("Alıcı", Arayuz.etiketAlani(alici)));
        form.add(Arayuz.satir("Alıcı talebi", Arayuz.etiketAlani(talep)));
        form.add(Arayuz.satir("Güncel durum", simdiki));
        sonraki.setForeground(Arayuz.MINT);
        form.add(Arayuz.satir("Sonraki durum", sonraki));
        form.add(Arayuz.satir("Hareket açıklaması", aciklama));
        panel.add(form, BorderLayout.CENTER);

        JButton iptal = Arayuz.dugme("Kapat", false);
        iptal.addActionListener(e -> dispose());
        kaydet.addActionListener(e -> durumGuncelle());
        panel.add(Arayuz.dugmeler(iptal, kaydet), BorderLayout.SOUTH);

        takipKutusu.addActionListener(e -> secimiGoster());
        secimiGoster();
        Arayuz.hazirla(this, panel);
    }

    private KargoBilgisi secilenKargo() {
        String takipNo = (String) takipKutusu.getSelectedItem();
        return kargoServisi.kargoSorgula(takipNo)
                .orElseThrow(() -> new IllegalArgumentException("Kargo bulunamadı."));
    }

    private void secimiGoster() {
        aciklama.setText("");
        if (takipKutusu.getItemCount() == 0) {
            takipKutusu.setEnabled(false);
            simdiki.setText("Güncellenecek aktif kargo yok.");
            kaydet.setEnabled(false);
            aciklama.setEnabled(false);
            return;
        }

        KargoBilgisi kargo = secilenKargo();
        // İptal veya iade talebi varsa sonraki durum buna göre gelir.
        KargoDurumu yeni = kargo.sonrakiDurum();
        alici.setText(kargo.getAlici().getAd() + " (" + kargo.getAlici().getSehir() + ")");
        alici.setCaretPosition(0);
        talep.setText(kargo.getAktifTalep() == null ? "Yok" : kargo.talepMetni());
        talep.setCaretPosition(0);
        simdiki.setText(kargo.getGuncelDurum().getEtiket());
        sonraki.setText(yeni == null ? "İşlemler tamamlandı." : yeni.getEtiket());
        kaydet.setEnabled(yeni != null);
        aciklama.setEnabled(yeni != null);
    }

    private void durumGuncelle() {
        try {
            KargoBilgisi kargo = secilenKargo();
            KargoDurumu yeni = kargo.sonrakiDurum();
            if (yeni == null) {
                secimiGoster();
                return;
            }
            if (aciklama.getText().isBlank()) {
                aciklama.requestFocusInWindow();
                throw new IllegalArgumentException("Hareket açıklamasını girin.");
            }

            String soru = kargo.getTakipNo() + " numaralı kargonun yeni durumu “"
                    + yeni.getEtiket() + "” olarak kaydedilsin mi?";
            if (JOptionPane.showConfirmDialog(this, soru, "Durumu onayla",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }

            kargoServisi.durumGuncelle(gorevli, kargo.getTakipNo(), yeni, aciklama.getText());
            JOptionPane.showMessageDialog(this, "Yeni durum: " + yeni.getEtiket(),
                    "Hareket kaydedildi", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException hata) {
            Arayuz.hata(this, hata.getMessage());
        }
    }
}
