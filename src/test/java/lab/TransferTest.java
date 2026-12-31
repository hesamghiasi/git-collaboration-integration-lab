package lab;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercises both payment routes through {@link TransferService}.
 * The tests compare quoted fees and posted balances, check the exact
 * transfer ceiling and cover refusals for invalid amounts, excessive
 * principal and insufficient funds.
 */
class TransferTest extends Fixtures {
    @Test void crossBorderReceipt() {
        Transfer t = desk.process(payment("x", "100.00", Route.INTERNATIONAL));
        assertEquals(Status.COMPLETED, t.status());
        money("1.00", t.fee());
        money("4900.00", source.balance());
        money("5084.00", foreign.balance());
        assertEquals(1, desk.audit().events().size());
    }

    @Test void domesticBoundary() {
        Transfer t = desk.process(payment("x", "1000.00", Route.DOMESTIC));
        money("10.00", t.fee());
        money("1000.00", local.balance());
        assertEquals(Status.COMPLETED, t.status());
    }

    @Test void overCeiling() {
        denied(payment("x", "1000.01", Route.DOMESTIC), "LIMIT");
        money("5000.00", source.balance());
        money("0.00", local.balance());
    }

    @Test void emptyAccount() {
        denied(new Transfer("x", "l", "s", BigDecimal.ONE, Route.DOMESTIC, day), "FUNDS");
    }

    @Test void negativePrincipal() {
        denied(payment("x", "-1", Route.INTERNATIONAL), "INVALID");
    }
}
