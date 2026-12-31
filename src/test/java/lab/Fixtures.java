package lab;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Supplies a fresh account registry and transfer service for each test instance.
 * The sample accounts support domestic USD payments and transfers to a EUR
 * account. A fixed business date keeps queries independent of the system clock.
 */
class Fixtures {
    final LocalDate day = LocalDate.of(2026, 3, 1);
    final Accounts accounts = new Accounts();
    final Account source = account("s", Currency.USD, "5000");
    final Account local = account("l", Currency.USD, "0");
    final Account foreign = account("f", Currency.EUR, "5000");
    final TransferService desk = new TransferService(accounts);

    Account account(String id, Currency currency, String balance) {
        Account account = new Account(id, new Customer(id, "Customer " + id),
                currency, new BigDecimal(balance));
        accounts.register(account);
        return account;
    }

    Transfer payment(String id, String amount, Route route) {
        return new Transfer(id, "s", route == Route.DOMESTIC ? "l" : "f",
                new BigDecimal(amount), route, day);
    }

    void denied(Transfer t, String reason) {
        desk.process(t);
        assertEquals(Status.REJECTED, t.status());
        assertEquals(reason, t.reason());
    }

    void money(String expected, BigDecimal actual) {
        assertEquals(new BigDecimal(expected), actual);
    }
}
