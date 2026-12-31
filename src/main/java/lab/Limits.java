package lab;

import java.math.BigDecimal;

/**
 * Checks one payment against a ceiling of 1,000 source currency units.
 * The principal may equal the ceiling. Fees and earlier payments do not
 * contribute to this check.
 */
public final class Limits {
    private final BigDecimal ceiling = new BigDecimal("1000");

    public boolean exceeded(BigDecimal amount) {
        return amount.compareTo(ceiling) > 0;
    }
}
