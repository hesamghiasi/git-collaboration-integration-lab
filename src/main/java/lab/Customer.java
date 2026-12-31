package lab;

import java.util.Objects;

public record Customer(String id, String name) {
    public Customer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        if (id.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException("Customer details required");
        }
    }
}
