package utils;

public class PriceUtils {
    public static int toIntPrice(String txt) {
        return Integer.parseInt(txt.replaceAll("[^0-9]", ""));
    }
}
