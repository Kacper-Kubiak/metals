package pl.kkubiak.metals.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ParseUtil {

    public static BigDecimal parsePrice(String priceStr) {
        try {
            BigDecimal bd = new BigDecimal(priceStr.trim());
            return bd.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ae) {
            throw new IllegalArgumentException("price must have exactly 2 decimal places");
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid price: " + priceStr);
        }
    }
}
