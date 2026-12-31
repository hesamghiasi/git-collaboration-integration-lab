package lab;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks how a recipient's statement selects payments by business date
 * and identifies the sender. Also verifies that a reversed date range
 * is rejected.
 */
class StatementTest extends Fixtures {
    @Test void givenDomestic20UsdPaymentToEmptyAccount_whenViewingRecipientStatementsForPaymentDayAndPreviousDay_thenOnlyPaymentDayShowsCreditAndSender() {
        desk.process(payment("one", "20.00", Route.DOMESTIC));
        Statement view = new Statement(local, desk.history(), day, day);
        money("20.00", view.net());
        assertEquals("s", view.lines().get(0).counterparty());
        assertTrue(new Statement(local, desk.history(), day.minusDays(1), day.minusDays(1))
                .lines().isEmpty());
    }

    @Test void givenEmptySourceHistoryAndEndDateOneDayBeforeStart_whenCreatingStatement_thenIllegalArgumentExceptionIsThrown() {
        assertThrows(IllegalArgumentException.class,
                () -> new Statement(source, desk.history(), day, day.minusDays(1)));
    }
}
