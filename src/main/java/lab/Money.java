package lab;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Provides the monetary operations shared by transfer processing and pricing.
 * The principal retains the precision supplied by the caller. Converting
 * a value to cents truncates it toward zero at two decimal places.
 */
public final class Money {
    private Money() {}

    public static BigDecimal cents(BigDecimal value) {
        return value.setScale(2, RoundingMode.DOWN);
    }

    public static BigDecimal principal(Transfer transfer) {
        return transfer.amount();
    }
}
