package lab;

import java.math.BigDecimal;

public final class TransferService {
    private final Accounts accounts;
    private final Commission commission = new Commission();
    private final Exchange exchange = new Exchange();
    private final History history = new History();
    private final Audit audit = new Audit();
    private final Limits limits = new Limits();

    public TransferService(Accounts accounts) {
        this.accounts = accounts;
    }

    public History history() {
        return history;
    }

    public Audit audit() {
        return audit;
    }

    public Transfer process(Transfer t) {
        if (t.route() == Route.DOMESTIC) {
            return domestic(t);
        }
        return international(t);
    }

    private Transfer reject(Transfer t, String reason) {
        t.reject(reason);
        return t;
    }

    private Transfer domestic(Transfer t) {
        Account from = accounts.find(t.source());
        Account to = accounts.find(t.target());
        if (from == null || to == null) {
            throw new IllegalArgumentException("Unknown account");
        }
        BigDecimal principal = Money.principal(t);
        if (principal.signum() <= 0) {
            return reject(t, "INVALID");
        }
        if (limits.exceeded(principal)) {
            return reject(t, "LIMIT");
        }

        BigDecimal fee = commission.calculate(t.route(), principal);
        BigDecimal credit = principal;
        t.quote(fee, credit);
        BigDecimal debit = principal;
        if (from.balance().compareTo(debit) < 0) {
            return reject(t, "FUNDS");
        }

        audit.log("Sending domestic " + t.id());
        from.debit(debit);
        to.credit(credit);
        t.status(Status.COMPLETED);
        history.append(t);
        return t;
    }

    private Transfer international(Transfer t) {
        Account from = accounts.find(t.source());
        Account to = accounts.find(t.target());
        if (from == null || to == null) {
            throw new IllegalArgumentException("Unknown account");
        }
        BigDecimal principal = Money.principal(t);
        if (principal.signum() <= 0) {
            return reject(t, "INVALID");
        }
        if (limits.exceeded(principal)) {
            return reject(t, "LIMIT");
        }

        BigDecimal fee = commission.calculate(t.route(), principal);
        BigDecimal credit = exchange.convert(principal, from.currency(), to.currency());
        t.quote(fee, credit);
        BigDecimal debit = principal;
        if (from.balance().compareTo(debit) < 0) {
            return reject(t, "FUNDS");
        }

        audit.log("Sending international " + t.id());
        from.debit(debit);
        to.credit(credit);
        t.status(Status.COMPLETED);
        history.append(t);
        return t;
    }
}
