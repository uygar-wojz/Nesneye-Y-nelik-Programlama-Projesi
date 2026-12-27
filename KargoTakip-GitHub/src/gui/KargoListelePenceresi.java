package gui;

import java.awt.*;
import java.awt.event.ActionListener;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.KargoBilgisi;
import model.KargoDurumu;
import model.KargoGorevlisi;
import servis.KargoServisi;

public final class KargoListelePenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    private final transient KargoServisi kargoServisi;
    private final JTable tablo;
    private static final int DURUM_SUTUNU = 6;
    private static final int TALEP_SUTUNU = 7;
    private final JRadioButton aktif = new JRadioButton("Aktif kargolar", true);
    private final JRadioButton teslim = new JRadioButton("Teslim edilenler");
    private final JRadioButton iade = new JRadioButton("İade ve iptal");
    private final JRadioButton tumu = new JRadioButton("Tümü");
    private final JLabel bilgi = new JLabel();
    // Tablo modelindeki satırlarla aynı sıradadır. Filtre kargonun kendisine bakar.
    private final transient List<KargoBilgisi> kargolar = new ArrayList<>();
    private final JButton detay = Arayuz.dugme("Hareket Geçmişi", false);
    private final JButton guncelle = Arayuz.dugme("Durumu Güncelle", true);
    private final JButton temizle = Arayuz.uyariDugmesi("Geçmişi Temizle");

    public KargoListelePenceresi(Window sahip, KargoServisi kargoServisi, KargoGorevlisi gorevli) {
        super(sahip, "Kargoları Listele");
        this.kargoServisi = kargoServisi;

        JPanel panel = Arayuz.govde();
        JPanel ust = new JPanel(new BorderLayout());
        ust.add(Arayuz.baslik("Kargolar"), BorderLayout.WEST);
        ButtonGroup grup = new ButtonGroup();
        JPanel filtreler = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        for (JRadioButton filtre : new JRadioButton[] {aktif, teslim, iade, tumu}) {
            filtre.setOpaque(false);
            filtre.setFont(bilgi.getFont());
            grup.add(filtre);
            filtreler.add(filtre);
        }
        ust.add(filtreler, BorderLayout.EAST);
        panel.add(ust, BorderLayout.NORTH);
        String[] sutunlar = {
                "Takip No", "Gönderici", "Çıkış Şehri", "Alıcı", "Varış Şehri", "Paket", "Durum", "Alıcı Talebi"
        };
        DefaultTableModel tabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }

            // Durum sütunu metne göre değil, enum sırasına göre sıralansın.
            @Override
            public Class<?> getColumnClass(int sutun) {
                return sutun == DURUM_SUTUNU ? KargoDurumu.class : Object.class;
            }
        };

        tabloyuDoldur(tabloModeli, kargoServisi.tumKargolar(gorevli));
        tablo = new JTable(tabloModeli);
        Arayuz.duzMetin(tablo.getDefaultRenderer(Object.class));
        // Sıralama enum değerini kullanır, kullanıcıya Türkçe etiketi gösterilir.
        tablo.getColumnModel().getColumn(DURUM_SUTUNU).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tablo, Object deger, boolean secili,
                    boolean odakta, int satir, int sutun) {
                super.getTableCellRendererComponent(tablo, deger, secili, odakta, satir, sutun);
                // Bekleyen iade veya iptal isteği de durum olarak yazılır.
                setText(kargolar.get(tablo.convertRowIndexToModel(satir)).durumMetni());
                return this;
            }
        });
        tablo.setRowHeight(32);
        tablo.setIntercellSpacing(new Dimension(0, 1));
        tablo.setPreferredScrollableViewportSize(new Dimension(1040, tablo.getRowHeight() * 10));
        TableRowSorter<DefaultTableModel> siralayici = new TableRowSorter<>(tabloModeli);
        siralayici.setSortsOnUpdates(true);
        siralayici.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> satir) {
                KargoBilgisi kargo = kargolar.get(satir.getIdentifier());
                if (aktif.isSelected()) {
                    return kargo.aktifMi();
                }
                if (teslim.isSelected()) {
                    return kargo.teslimTamamlandiMi();
                }
                return tumu.isSelected() || kargo.iadeVeyaIptalMi();
            }
        });
        tablo.setRowSorter(siralayici);
        tablo.setFillsViewportHeight(true);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.setShowVerticalLines(false);
        tablo.getTableHeader().setReorderingAllowed(false);
        panel.add(new JScrollPane(tablo), BorderLayout.CENTER);

        ActionListener filtreDegisti = e -> {
            tablo.clearSelection();
            siralayici.sort();
            listeyiGuncelle(0);
        };
        aktif.addActionListener(filtreDegisti);
        teslim.addActionListener(filtreDegisti);
        iade.addActionListener(filtreDegisti);
        tumu.addActionListener(filtreDegisti);
        JButton kapat = Arayuz.dugme("Kapat", false);

        detay.addActionListener(e -> {
            KargoBilgisi kargo = secilenKargo();
            if (kargo != null) {
                new KargoSorgulaPenceresi(this, kargo).setVisible(true);
            }
        });

        guncelle.addActionListener(e -> {
            KargoBilgisi kargo = secilenKargo();
            if (kargo != null) {
                int secim = tablo.getSelectedRow();
                int satir = tablo.convertRowIndexToModel(secim);
                String takipNo = kargo.getTakipNo();
                new DurumGuncellePenceresi(this, kargoServisi, gorevli, takipNo).setVisible(true);
                KargoBilgisi son = kargoServisi.kargoSorgula(takipNo).orElseThrow();
                kargolar.set(satir, son);
                tabloModeli.setValueAt(son.talepMetni(), satir, TALEP_SUTUNU);
                tabloModeli.setValueAt(son.getGuncelDurum(), satir, DURUM_SUTUNU);
                int yeniSatir = tablo.convertRowIndexToView(satir);
                listeyiGuncelle(yeniSatir < 0 ? secim : yeniSatir);
            }
        });

        temizle.addActionListener(e -> gecmisiTemizle(gorevli, tabloModeli));
        kapat.addActionListener(e -> dispose());
        tablo.getSelectionModel().addListSelectionListener(e -> dugmeleriGuncelle());
        listeyiGuncelle(0);

        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.add(bilgi, BorderLayout.CENTER);
        altPanel.add(Arayuz.dugmeler(kapat, detay, guncelle, temizle), BorderLayout.EAST);
        panel.add(altPanel, BorderLayout.SOUTH);

        Arayuz.hazirla(this, panel);
    }

    private void tabloyuDoldur(DefaultTableModel model, List<KargoBilgisi> yeniKargolar) {
        model.setRowCount(0);
        kargolar.clear();
        kargolar.addAll(yeniKargolar);
        for (KargoBilgisi kargo : kargolar) {
            model.addRow(new Object[] {
                    kargo.getTakipNo(), kargo.getGonderici().getAd(), kargo.getGonderici().getSehir(),
                    kargo.getAlici().getAd(), kargo.getAlici().getSehir(), kargo.getPaketAciklamasi(),
                    kargo.getGuncelDurum(), kargo.talepMetni()
            });
        }
    }

    private void gecmisiTemizle(KargoGorevlisi gorevli, DefaultTableModel model) {
        int adet = tablo.getRowCount();
        if (!teslim.isSelected() || adet == 0) {
            return;
        }
        String mesaj = "Teslim edilen " + adet + " kargo tüm hareketleriyle birlikte silinecek.\n"
                + "Aktif kargolar, iadeler ve müşteri kayıtları korunacak.\n\n"
                + "Bu işlem geri alınamaz. Devam etmek istiyor musunuz?";
        String[] secenekler = {"İptal", "Teslim Edilenleri Sil"};
        int secim = JOptionPane.showOptionDialog(this, mesaj, "Teslim Geçmişini Temizle",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, secenekler, secenekler[0]);
        if (secim != 1) {
            return;
        }
        try {
            int silinen = kargoServisi.teslimEdilenleriTemizle(gorevli);
            tablo.clearSelection();
            tabloyuDoldur(model, kargoServisi.tumKargolar(gorevli));
            listeyiGuncelle(0);
            bilgi.setText("Teslim edilen " + silinen + " kargo silindi.");
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException hata) {
            Arayuz.hata(this, hata.getMessage());
        }
    }

    private void listeyiGuncelle(int secim) {
        int gorunen = tablo.getRowCount();
        int toplam = tablo.getModel().getRowCount();
        guncelle.setVisible(!teslim.isSelected());
        temizle.setVisible(teslim.isSelected());
        temizle.setEnabled(teslim.isSelected() && gorunen > 0);
        if (toplam == 0) {
            bilgi.setText("Henüz kayıtlı kargo yok.");
        } else if (gorunen == 0) {
            bilgi.setText(aktif.isSelected() ? "Aktif kargo yok."
                    : iade.isSelected() ? "İade veya iptal yok." : "Henüz teslim edilen kargo yok.");
        } else {
            bilgi.setText("Gösterilen: " + gorunen + "     Toplam: " + toplam);
            int satir = Math.min(secim, gorunen - 1);
            tablo.setRowSelectionInterval(satir, satir);
            tablo.scrollRectToVisible(tablo.getCellRect(satir, 0, true));
        }
        dugmeleriGuncelle();
    }

    private void dugmeleriGuncelle() {
        int satir = tablo.getSelectedRow();
        boolean secili = satir >= 0 && satir < tablo.getRowCount();
        detay.setEnabled(secili);
        guncelle.setEnabled(secili && kargolar.get(tablo.convertRowIndexToModel(satir)).aktifMi());
    }

    private KargoBilgisi secilenKargo() {
        int satir = tablo.getSelectedRow();
        if (satir < 0 || satir >= tablo.getRowCount()) {
            return null;
        }
        // JTable sıralandığında ekrandaki sıra ile modeldeki sıra değişebilir.
        String takipNo = (String) tablo.getValueAt(satir, 0);
        return kargoServisi.kargoSorgula(takipNo).orElse(null);
    }

}
