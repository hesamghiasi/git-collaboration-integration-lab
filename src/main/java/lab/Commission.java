package lab;

import java.math.BigDecimal;

public final class Commission {
    public BigDecimal calculate(Route route, BigDecimal principal) {
        BigDecimal rate = new BigDecimal("0.01");
        return Money.cents(principal.multiply(rate));
    }
}
