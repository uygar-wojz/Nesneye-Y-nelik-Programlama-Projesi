package gui;

import java.awt.*;
import java.io.UncheckedIOException;
import javax.swing.*;
import model.KargoGorevlisi;
import servis.MusteriServisi;

public final class MusteriEklePenceresi extends JDialog {
    private static final long serialVersionUID = 1L;

    public MusteriEklePenceresi(Window sahip, MusteriServisi musteriServisi, KargoGorevlisi gorevli) {
        super(sahip, "Müşteri Ekle");

        JPanel panel = Arayuz.govde();
        panel.add(Arayuz.baslik("Müşteri bilgileri"), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(5, 1, 0, 10));

        JComboBox<String> turSecimi = new JComboBox<>(new String[] {"Gönderici", "Alıcı"});
        JTextField adAlani = new JTextField(23);
        JTextField telefonAlani = new JTextField(23);
        JTextField sehirAlani = new JTextField(23);
        JTextField adresAlani = new JTextField(23);

        form.add(Arayuz.satir("Müşteri türü", turSecimi));
        form.add(Arayuz.satir("Ad soyad", adAlani));
        form.add(Arayuz.satir("Telefon", telefonAlani));
        form.add(Arayuz.satir("Şehir", sehirAlani));
        form.add(Arayuz.satir("Adres", adresAlani));
        panel.add(form, BorderLayout.CENTER);

        JButton iptalButonu = Arayuz.dugme("İptal", false);
        JButton kaydetButonu = Arayuz.dugme("Kaydet", true);
        panel.add(Arayuz.dugmeler(iptalButonu, kaydetButonu), BorderLayout.SOUTH);

        iptalButonu.addActionListener(e -> dispose());
        kaydetButonu.addActionListener(e -> {
            String ad = adAlani.getText();
            String telefon = telefonAlani.getText();
            String sehir = sehirAlani.getText();
            String adres = adresAlani.getText();

            try {
                if (turSecimi.getSelectedIndex() == 0) {
                    musteriServisi.gondericiEkle(gorevli, ad, telefon, sehir, adres);
                } else {
                    musteriServisi.aliciEkle(gorevli, ad, telefon, sehir, adres);
                }
                JOptionPane.showMessageDialog(this, turSecimi.getSelectedItem() + " kaydedildi.",
                        "Müşteri Ekle", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException hata) {
                Arayuz.hata(this, hata.getMessage());
            }
        });

        getRootPane().setDefaultButton(kaydetButonu);
        Arayuz.hazirla(this, panel);
    }
}
