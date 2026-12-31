package lab;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Summarizes completed transfers for one account over an inclusive date range.
 * Construction selects matching entries from {@link History} and captures
 * their movements in processing order. Later transfers do not change the
 * statement. Net movement excludes the opening balance.
 */
public final class Statement {
    private final String account;
    private final Currency currency;
    private final List<Line> lines;

    public Statement(Account account, History history, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("Invalid statement period");
        }
        this.account = account.id();
        currency = account.currency();
        List<Line> selected = new ArrayList<>();
        for (var row : history.forAccount(this.account)) {
            if (row.status() != Status.COMPLETED) {
                continue;
            }
            if (row.date().isBefore(start) || row.date().isAfter(end)) {
                continue;
            }
            boolean outgoing = this.account.equals(row.source());
            String other = outgoing ? row.target() : row.source();
            BigDecimal movement = outgoing ? row.amount().negate() : row.credit();
            selected.add(new Line(row.id(), row.date(), other, movement));
        }
        lines = List.copyOf(selected);
    }

    public String account() {
        return account;
    }

    public Currency currency() {
        return currency;
    }

    public List<Line> lines() {
        return lines;
    }

    public BigDecimal incoming() {
        return lines.stream()
                .map(Line::movement)
                .filter(value -> value.signum() > 0)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public BigDecimal outgoing() {
        return lines.stream()
                .map(Line::movement)
                .filter(value -> value.signum() < 0)
                .reduce(new BigDecimal("0.00"), BigDecimal::add)
                .negate();
    }

    public BigDecimal net() {
        return incoming().subtract(outgoing());
    }

    /**
     * Describes one payment from the statement account's perspective.
     *
     * @param id transfer identifier
     * @param date business date supplied with the transfer
     * @param counterparty identifier of the account on the other side of the payment
     * @param movement signed amount in the statement currency, negative for an
     *                 outgoing principal and positive for an incoming credit
     */
    public record Line(String id, LocalDate date, String counterparty, BigDecimal movement) {}
}
