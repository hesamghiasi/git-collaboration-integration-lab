package lab;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
    private Money() {}

    public static BigDecimal cents(BigDecimal value) {
        return value.setScale(2, RoundingMode.DOWN);
    }

    public static BigDecimal principal(Transfer transfer) {
        return transfer.amount();
    }
}
