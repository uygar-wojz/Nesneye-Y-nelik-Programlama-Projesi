package servis;

import java.util.Random;

public class RastgeleTakipNoUretici implements TakipNoUretici {
    private final Random random = new Random();

    @Override
    public String uret(){
        int sayi = 10000000 + random.nextInt(90000000);

        return "KRG-" + sayi;
    }
}