package lab;

import java.math.BigDecimal;
import java.util.Objects;

public final class Account {
    private final String id;
    private final Customer owner;
    private final Currency currency;
    private BigDecimal balance;
    private boolean active = true;

    public Account(String id, Customer owner, Currency currency, BigDecimal opening) {
        this.id = Objects.requireNonNull(id);
        this.owner = Objects.requireNonNull(owner);
        this.currency = Objects.requireNonNull(currency);
        if (id.isBlank() || opening.signum() < 0) {
            throw new IllegalArgumentException("Invalid account");
        }
        balance = opening.setScale(2);
    }

    public String id() {
        return id;
    }

    public Customer owner() {
        return owner;
    }

    public Currency currency() {
        return currency;
    }

    public BigDecimal balance() {
        return balance;
    }

    public boolean active() {
        return active;
    }

    public void freeze() {
        active = false;
    }

    void debit(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }
}
