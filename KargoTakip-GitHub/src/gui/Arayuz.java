package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;

// Ekranlarda aynı renkleri, ölçüleri ve Türkçe düğmeleri kullanmak için.
final class Arayuz {
    static final Color ZEMIN = new Color(0x1C2731);
    static final Color UST_BANT = new Color(0x10171F);
    static final Color MINT = new Color(0x55E2C2);
    static final Color SOLUK = new Color(0xB9CAD5);
    private static final Color YAZI = new Color(0xF1F7FA);
    private static final Color KOYU_YAZI = new Color(0x102036);
    private static final Color ALAN = new Color(0x101B25);
    private static final Color IKINCIL = new Color(0x324250);
    private static final Color CERCEVE = new Color(0x617889);
    private static final Color SECIM = new Color(0x18574E);
    private static final Color PASIF = new Color(0x283744);
    private static final int ONAY_GENISLIGI = 460;
    private static final int EN_FAZLA_ONAY_YUKSEKLIGI = 260;

    private Arayuz() {
    }

    static void ayarla() {
        FontUIResource yazi = new FontUIResource("Segoe UI", Font.PLAIN, 14);
        for (String tip : new String[] {"Button", "Label", "Table", "TableHeader", "RadioButton",
                "TextField", "TextArea", "ComboBox", "OptionPane", "List", "ToolTip"}) {
            UIManager.put(tip + ".font", yazi);
            UIManager.put(tip + ".foreground", YAZI);
        }
        UIManager.put("Panel.background", ZEMIN);
        UIManager.put("Label.disabledForeground", SOLUK);
        UIManager.put("RadioButton.background", ZEMIN);
        UIManager.put("RadioButton.focus", MINT);
        UIManager.put("RadioButton.icon", filtreSimgesi());
        UIManager.put("ToolTip.background", IKINCIL);
        alanlariAyarla();
        dugmeleriAyarla();

        UIManager.put("OptionPane.background", ZEMIN);
        UIManager.put("OptionPane.messageForeground", YAZI);
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
        UIManager.put("OptionPane.okButtonText", "Tamam");
        UIManager.put("OptionPane.cancelButtonText", "İptal");
    }

    private static void alanlariAyarla() {
        Border cizgi = BorderFactory.createLineBorder(CERCEVE);
        for (String tip : new String[] {"TextField", "TextArea", "List", "ComboBox", "Table"}) {
            UIManager.put(tip + ".background", ALAN);
            UIManager.put(tip + ".selectionBackground", SECIM);
            UIManager.put(tip + ".selectionForeground", YAZI);
        }
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(cizgi,
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        UIManager.put("TextField.caretForeground", MINT);
        UIManager.put("TextField.inactiveForeground", SOLUK);
        UIManager.put("TextField.inactiveBackground", ALAN);
        UIManager.put("TextField.disabledBackground", PASIF);
        UIManager.put("TextArea.caretForeground", MINT);
        UIManager.put("TextArea.inactiveBackground", ALAN);
        // Ok ve kaydırma çubuğu için tema renklerini kullanan Swing bileşenleri.
        UIManager.put("ComboBoxUI", "javax.swing.plaf.basic.BasicComboBoxUI");
        UIManager.put("ComboBox.disabledBackground", PASIF);
        UIManager.put("ComboBox.disabledForeground", SOLUK);
        UIManager.put("ComboBox.buttonBackground", IKINCIL);
        UIManager.put("ComboBox.buttonDarkShadow", MINT);
        UIManager.put("ComboBox.buttonShadow", CERCEVE);
        UIManager.put("ComboBox.buttonHighlight", IKINCIL);
        UIManager.put("ComboBox.border", cizgi);
        UIManager.put("ComboBox.padding", new Insets(2, 7, 2, 7));
        UIManager.put("List.cellNoFocusBorder", BorderFactory.createEmptyBorder(4, 8, 4, 8));
        UIManager.put("List.focusCellHighlightBorder", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MINT), BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        // Satır seçimi kesintisiz görünsün, metinler hücre kenarına dayanmasın.
        UIManager.put("Table.gridColor", IKINCIL);
        UIManager.put("Table.cellNoFocusBorder", BorderFactory.createEmptyBorder(1, 6, 1, 6));
        UIManager.put("Table.focusCellHighlightBorder", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MINT), BorderFactory.createEmptyBorder(0, 5, 0, 5)));
        UIManager.put("TableHeader.background", IKINCIL);
        UIManager.put("TableHeader.cellBorder", BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, CERCEVE),
                BorderFactory.createEmptyBorder(4, 3, 4, 3)));
        UIManager.put("Viewport.background", ALAN);
        UIManager.put("ScrollPane.background", ALAN);
        UIManager.put("ScrollPane.border", cizgi);
        UIManager.put("ScrollBarUI", "javax.swing.plaf.basic.BasicScrollBarUI");
        UIManager.put("ScrollBar.track", ALAN);
        UIManager.put("ScrollBar.trackHighlight", SECIM);
        UIManager.put("ScrollBar.thumb", IKINCIL);
        UIManager.put("ScrollBar.thumbHighlight", IKINCIL);
        UIManager.put("ScrollBar.thumbShadow", IKINCIL);
        UIManager.put("ScrollBar.thumbDarkShadow", SOLUK);
    }

    private static Icon filtreSimgesi() {
        return new Icon() {
            @Override
            public int getIconWidth() {
                return 14;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }

            @Override
            public void paintIcon(Component bilesen, Graphics g, int x, int y) {
                boolean secili = ((JRadioButton) bilesen).isSelected();
                Graphics2D kalem = (Graphics2D) g.create();
                kalem.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                kalem.setColor(secili ? MINT : SOLUK);
                kalem.drawOval(x + 1, y + 1, 12, 12);
                if (secili) {
                    kalem.fillOval(x + 3, y + 3, 8, 8);
                }
                kalem.dispose();
            }
        };
    }

    private static void dugmeleriAyarla() {
        // Swing'in kendi onay ve mesaj pencerelerindeki düğmeler.
        UIManager.put("Button.background", IKINCIL);
        UIManager.put("Button.select", SECIM);
        UIManager.put("Button.focus", CERCEVE);
        UIManager.put("Button.disabledText", SOLUK);
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    static JLabel baslik(String metin) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(etiket.getFont().deriveFont(Font.BOLD, 19f));
        return etiket;
    }

    static JLabel bilgi(String metin) {
        JLabel etiket = new JLabel(metin);
        etiket.setForeground(SOLUK);
        return etiket;
    }

    static JButton dugme(String metin, boolean ana) {
        return dugme(metin, ana ? MINT : IKINCIL, ana ? KOYU_YAZI : YAZI);
    }

    static JButton uyariDugmesi(String metin) {
        return dugme(metin, new Color(0x552F38), new Color(0xFFB6BC));
    }

    private static JButton dugme(String metin, Color zemin, Color yazi) {
        JButton dugme = new JButton(metin);
        dugme.setFont(dugme.getFont().deriveFont(Font.BOLD));
        dugme.setContentAreaFilled(false);
        dugme.setOpaque(true);
        dugme.setBackground(zemin);
        dugme.setForeground(yazi);
        dugme.addChangeListener(e -> {
            ButtonModel durum = dugme.getModel();
            if (!durum.isEnabled()) {
                dugme.setBackground(PASIF);
            } else if (durum.isPressed()) {
                dugme.setBackground(zemin.darker());
            } else {
                dugme.setBackground(zemin);
            }
        });
        dugme.setBorder(BorderFactory.createEmptyBorder(9, 17, 10, 17));
        dugme.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return dugme;
    }

    static JPanel govde() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        return panel;
    }

    static JPanel satir(String metin, JComponent alan) {
        if (alan instanceof JComboBox<?>) {
            JComboBox<?> kutu = (JComboBox<?>) alan;
            if (kutu.isEditable() && kutu.getEditor().getEditorComponent() instanceof JTextField) {
                JTextField alanMetni = (JTextField) kutu.getEditor().getEditorComponent();
                alanMetni.setBorder(BorderFactory.createEmptyBorder(0, 9, 0, 9));
            }
        }
        JPanel satir = new JPanel(new BorderLayout(12, 0));
        JLabel etiket = new JLabel(metin);
        etiket.setPreferredSize(new Dimension(155, 36));
        etiket.setLabelFor(alan);
        satir.add(etiket, BorderLayout.WEST);
        satir.add(alan, BorderLayout.CENTER);
        return satir;
    }

    static JPanel dugmeler(JButton... dugmeler) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (JButton dugme : dugmeler) {
            panel.add(dugme);
        }
        return panel;
    }

    static void hazirla(JDialog pencere, JPanel panel) {
        pencere.setModal(true);
        pencere.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        pencere.setContentPane(panel);
        pencere.getRootPane().registerKeyboardAction(e -> pencere.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pencere.pack();
        pencere.setLocationRelativeTo(pencere.getOwner());
    }

    // Salt okunur, satır saran ve HTML yorumlamayan metin alanı.
    static JTextArea metinAlani() {
        JTextArea alan = new JTextArea();
        alan.setEditable(false);
        alan.setLineWrap(true);
        alan.setWrapStyleWord(true);
        alan.setMargin(new Insets(11, 14, 11, 14));
        return alan;
    }

    // JLabel "<html>" ile başlayan yazıyı biçimlendirir. Kullanıcının yazdığı metin olduğu gibi görünsün.
    static void duzMetin(Object gorunum) {
        if (gorunum instanceof JComponent) {
            ((JComponent) gorunum).putClientProperty("html.disable", Boolean.TRUE);
        }
    }

    // Kısa metin etiket gibi görünür. Uzun metin formu genişletmez, kaydırılarak okunur.
    static JScrollPane etiketAlani(JTextArea alan) {
        alan.setMargin(new Insets(8, 0, 8, 0));
        alan.setBackground(ZEMIN);
        alan.setFocusable(false);
        JScrollPane kaydirma = new JScrollPane(alan);
        kaydirma.setBorder(null);
        kaydirma.setPreferredSize(new Dimension(325, 36));
        return kaydirma;
    }

    // Uzun bilgi pencereyi büyütmez, sığmayan kısım kaydırılarak okunur.
    static boolean onay(Component sahip, String baslik, String bilgi, String soru) {
        JTextArea alan = metinAlani();
        alan.setText(bilgi);
        alan.setCaretPosition(0);
        alan.setSize(ONAY_GENISLIGI, Short.MAX_VALUE);
        int yukseklik = Math.min(alan.getPreferredSize().height, EN_FAZLA_ONAY_YUKSEKLIGI);

        JScrollPane kaydirma = new JScrollPane(alan);
        Insets kenar = kaydirma.getInsets();
        kaydirma.setPreferredSize(new Dimension(ONAY_GENISLIGI + kenar.left + kenar.right,
                yukseklik + kenar.top + kenar.bottom));
        return JOptionPane.showConfirmDialog(sahip, new Object[] {kaydirma, soru}, baslik,
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static void hata(Component sahip, String mesaj) {
        JOptionPane.showMessageDialog(sahip, mesaj, "İşlem tamamlanamadı", JOptionPane.ERROR_MESSAGE);
    }
}
