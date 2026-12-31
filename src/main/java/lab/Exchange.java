package lab;

import java.math.BigDecimal;

public final class Exchange {
    public BigDecimal convert(BigDecimal amount, Currency source, Currency target) {
        if (source == target) {
            return amount;
        }
        BigDecimal rate = new BigDecimal("0.84");
        return Money.cents(amount.multiply(rate));
    }
}
