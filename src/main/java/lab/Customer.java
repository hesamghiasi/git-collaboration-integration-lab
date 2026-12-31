package lab;

import java.util.Objects;

/**
 * Identifies an account owner. Record equality compares both fields.
 *
 * @param id nonblank customer identifier
 * @param name nonblank customer name
 */
public record Customer(String id, String name) {
    public Customer {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        if (id.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException("Customer details required");
        }
    }
}
