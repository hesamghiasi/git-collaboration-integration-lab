package lab;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Carries a payment request and its processing outcome.
 * The caller supplies account IDs, a principal, a route and a business date.
 * {@link TransferService#process(Transfer)} updates the same object with
 * the quote and outcome. A rejected transfer may retain a quote if the
 * funds check failed after pricing.
 */
public final class Transfer {
    private final String id;
    private final String source;
    private final String target;
    private final BigDecimal amount;
    private final Route route;
    private final LocalDate date;
    private Status status = Status.NEW;
    private String reason;
    private BigDecimal fee = BigDecimal.ZERO;
    private BigDecimal credit = BigDecimal.ZERO;

    public Transfer(String id, String source, String target, BigDecimal amount,
                    Route route, LocalDate date) {
        this.id = id;
        this.source = source;
        this.target = target;
        this.amount = amount;
        this.route = route;
        this.date = date;
    }

    public String id() {
        return id;
    }

    public String source() {
        return source;
    }

    public String target() {
        return target;
    }

    public BigDecimal amount() {
        return amount;
    }

    public Route route() {
        return route;
    }

    public LocalDate date() {
        return date;
    }

    public Status status() {
        return status;
    }

    public String reason() {
        return reason;
    }

    public BigDecimal fee() {
        return fee;
    }

    public BigDecimal credit() {
        return credit;
    }

    void quote(BigDecimal fee, BigDecimal credit) {
        this.fee = fee;
        this.credit = credit;
    }

    void status(Status next) {
        status = next;
    }

    void reject(String reason) {
        status(Status.REJECTED);
        this.reason = reason;
    }
}
