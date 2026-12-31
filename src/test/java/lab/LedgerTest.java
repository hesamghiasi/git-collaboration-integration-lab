package lab;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks account registration, rejection of zero amounts and history queries.
 * The history cases exercise both sides of a transfer and verify that
 * callers cannot clear the returned list.
 */
class LedgerTest extends Fixtures {
    @Test void givenSameDayDomestic10UsdAndInternational20UsdPaymentsFromOneSender_whenQueryingHistory_thenBothSidesAreIndexedByDateAndAccountAndHistoryIsReadOnly() {
        desk.process(payment("one", "10.00", Route.DOMESTIC));
        desk.process(payment("two", "20.00", Route.INTERNATIONAL));
        assertEquals(2, desk.history().on(day).size());
        assertEquals(0, desk.history().on(day.plusDays(1)).size());
        assertEquals("two", desk.history().forAccount("f").get(0).id());
        assertEquals(2, desk.history().forAccount("s").size());
        assertThrows(UnsupportedOperationException.class, () -> desk.history().all().clear());
    }

    @Test void givenRegisteredLocalAccount_whenRegisteringItAgain_thenRegistrationFailsAndOwnerHasOneAccount() {
        assertThrows(IllegalArgumentException.class, () -> accounts.register(local));
        assertEquals(List.of(local), accounts.ownedBy(local.owner()));
    }

    @Test void givenZeroDollarDomesticPayment_whenProcessed_thenRejectedAsInvalid() {
        denied(payment("zero", "0", Route.DOMESTIC), "INVALID");
    }
}
