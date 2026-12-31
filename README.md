# Transfer integration lab

Use JDK 17 and Maven 3.9. Run `mvn clean test` at the repository root. This in-memory library runs through JUnit. Start with TransferTest and Fixtures.

A single-threaded desk registers customer accounts in Accounts. Each new Transfer carries a unique caller-supplied ID, account IDs, source principal, route and business date. Submit once through TransferService.process. Use fresh accounts per test. The service owns the history and audit stream for its lifetime. No persistence or clock is involved.

Domestic payments should stay in one currency. International payments exchange USD for EUR at 0.845 or EUR for USD at 1.18. Commission belongs to the source side. The legacy desk checks a 1000 per-transfer ceiling, quotes a flat 1%, truncates some values and records successful payments. Its validation, settlement and reporting have known gaps. Assigned issues define the target behavior. Preserve the existing API used by tests and update obsolete assertions.


