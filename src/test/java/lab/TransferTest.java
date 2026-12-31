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
    @Test void given5000UsdSenderAnd5000EurRecipientAndInternational100UsdPayment_whenProcessed_thenPaymentCompletesWithFeeUpdatedBalancesAndOneAuditEvent() {
        Transfer t = desk.process(payment("x", "100.00", Route.INTERNATIONAL));
        assertEquals(Status.COMPLETED, t.status());
        money("1.00", t.fee());
        money("4900.00", source.balance());
        money("5084.00", foreign.balance());
        assertEquals(1, desk.audit().events().size());
    }

    @Test void given5000UsdSenderAndEmptyRecipientAndDomestic1000UsdPaymentAtLimit_whenProcessed_thenPaymentCompletesWith10UsdFeeAndFullCredit() {
        Transfer t = desk.process(payment("x", "1000.00", Route.DOMESTIC));
        money("10.00", t.fee());
        money("1000.00", local.balance());
        assertEquals(Status.COMPLETED, t.status());
    }

    @Test void given5000UsdSenderAndEmptyRecipientAndDomesticPaymentOneCentOver1000UsdLimit_whenProcessed_thenRejectedForLimitWithBalancesUnchanged() {
        denied(payment("x", "1000.01", Route.DOMESTIC), "LIMIT");
        money("5000.00", source.balance());
        money("0.00", local.balance());
    }

    @Test void givenEmptySenderAndRecipientWith5000UsdAndDomesticOneDollarPayment_whenProcessed_thenRejectedForInsufficientFunds() {
        denied(new Transfer("x", "l", "s", BigDecimal.ONE, Route.DOMESTIC, day), "FUNDS");
    }

    @Test void givenInternationalPaymentOfNegativeOneDollar_whenProcessed_thenRejectedAsInvalid() {
        denied(payment("x", "-1", Route.INTERNATIONAL), "INVALID");
    }
}
