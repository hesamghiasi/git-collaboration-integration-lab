package lab;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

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
