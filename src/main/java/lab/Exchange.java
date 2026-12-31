package lab;

import java.math.BigDecimal;

/**
 * Calculates the recipient's credit in the target currency.
 * Matching currencies preserve the original amount. For either direction
 * between different currencies, the converter multiplies by 0.84 and
 * truncates the result to cents.
 */
public final class Exchange {
    public BigDecimal convert(BigDecimal amount, Currency source, Currency target) {
        if (source == target) {
            return amount;
        }
        BigDecimal rate = new BigDecimal("0.84");
        return Money.cents(amount.multiply(rate));
    }
}
