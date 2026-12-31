package lab;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Keeps transfers in the order the service appends them.
 * Account queries match either side of a payment. Each query returns an
 * unmodifiable list that still refers to the original mutable transfers.
 */
public final class History {
    private final List<Transfer> rows = new ArrayList<>();

    void append(Transfer transfer) {
        rows.add(transfer);
    }

    public List<Transfer> all() {
        return List.copyOf(rows);
    }

    public List<Transfer> forAccount(String id) {
        return rows.stream()
                .filter(row -> Objects.equals(id, row.source()) || Objects.equals(id, row.target()))
                .toList();
    }

    public List<Transfer> on(LocalDate date) {
        return rows.stream()
                .filter(row -> Objects.equals(date, row.date()))
                .toList();
    }
}
