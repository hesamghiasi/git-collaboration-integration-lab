package lab;

import java.math.BigDecimal;

public final class Limits {
    private final BigDecimal ceiling = new BigDecimal("1000");

    public boolean exceeded(BigDecimal amount) {
        return amount.compareTo(ceiling) > 0;
    }
}
