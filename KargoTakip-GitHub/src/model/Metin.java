package model;

import java.util.regex.Pattern;

public final class Metin {
    // Normal boşluklar aynen kalır. Sekme, satır sonu ve özel boşluklar dosya alanını bölmez.
    private static final Pattern OZEL_BOSLUK = Pattern.compile("[\\s&&[^ ]]+", Pattern.UNICODE_CHARACTER_CLASS);

    private Metin() {
    }

    public static String tekSatir(String deger) {
        return deger == null ? "" : OZEL_BOSLUK.matcher(deger).replaceAll(" ").strip();
    }

    public static String zorunlu(String deger, String hataMesaji) {
        String metin = tekSatir(deger);
        if (metin.isEmpty()) {
            throw new IllegalArgumentException(hataMesaji);
        }
        return metin;
    }

    public static String takipNo(String deger) {
        String numara = deger == null ? "" : deger.strip();
        if (numara.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Takip numarası kontrol karakteri içeremez.");
        }
        return zorunlu(numara, "Takip numarası boş olamaz.");
    }
}
