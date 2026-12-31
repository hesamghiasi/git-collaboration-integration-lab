package lab;

import java.math.BigDecimal;

/**
 * Quotes one percent of the source principal for either payment route.
 * The calculation truncates the fee to cents using {@link Money#cents(BigDecimal)}
 * and leaves both account balances unchanged.
 */
public final class Commission {
    public BigDecimal calculate(Route route, BigDecimal principal) {
        BigDecimal rate = new BigDecimal("0.01");
        return Money.cents(principal.multiply(rate));
    }
}
