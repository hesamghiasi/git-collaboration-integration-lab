package lab;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

public final class Accounts {
    private final Map<String, Account> entries = new HashMap<>();

    public void register(Account account) {
        if (entries.putIfAbsent(account.id(), account) != null) {
            throw new IllegalArgumentException("Duplicate account " + account.id());
        }
    }

    public Account find(String id) {
        return entries.get(id);
    }

    public List<Account> ownedBy(Customer customer) {
        return entries.values().stream()
                .filter(account -> account.owner().equals(customer))
                .sorted((left, right) -> left.id().compareTo(right.id()))
                .toList();
    }
}
