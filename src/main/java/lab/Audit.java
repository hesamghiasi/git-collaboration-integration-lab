package lab;

import java.util.List;
import java.util.ArrayList;

/**
 * Collects messages in the order a transfer service writes them.
 * The service logs its intent to send money before updating balances.
 * A message alone therefore cannot confirm settlement.
 */
public final class Audit {
    private final List<String> events = new ArrayList<>();

    void log(String event) {
        events.add(event);
    }

    public List<String> events() {
        return List.copyOf(events);
    }
}
