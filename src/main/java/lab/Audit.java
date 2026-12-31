package lab;

import java.util.List;
import java.util.ArrayList;

public final class Audit {
    private final List<String> events = new ArrayList<>();

    void log(String event) {
        events.add(event);
    }

    public List<String> events() {
        return List.copyOf(events);
    }
}
