# Transfer integration lab

Use JDK 17 and Maven 3.9. Run `mvn clean test` at the repository root. This in-memory library runs through JUnit. Start with TransferTest and Fixtures.

A single-threaded desk registers customer accounts in Accounts. Each new Transfer carries a unique caller-supplied ID, account IDs, source principal, route and business date. Submit once through TransferService.process. Use fresh accounts per test. The service owns the history and audit stream for its lifetime. No persistence or clock is involved.

Domestic payments should stay in one currency. International payments exchange USD for EUR at 0.845 or EUR for USD at 1.18. Commission belongs to the source side. The legacy desk checks a 1000 per-transfer ceiling, quotes a flat 1%, truncates some values and records successful payments. Its validation, settlement and reporting have known gaps. Assigned issues define the target behavior. Preserve the existing API used by tests and update obsolete assertions.

## Four-person workflow

1. Record the initial main SHA. Each person branches from it once and implements their three issues together on feature/A, B, C or D. Include regression tests and link all three issues in one review PR against main. Never merge these PRs.
2. Review each of the other three PRs. Trace a transfer through both routes, check evidence at boundaries and explain any interactions with your own work. Freeze all four reviewed SHAs.
3. From the initial SHA create main-{student-name}-merged. Merge each frozen SHA with `git merge --no-ff <sha>`. Resolve, stage, finish the merge and test after each step.
4. From the same initial SHA create main-{student-name}-rebase. For each frozen SHA create a fresh local scratch branch there. Rebase it onto your current integration branch, resolve and continue, then switch back to the integration branch and merge the scratch branch with `git merge --ff-only <scratch>`. Never rewrite the shared branches.
5. Push only your own feature and two integration branches. Submit both commit graphs, test results, review links and a record of conflicts, decisions and any behavior differences. Compare the final trees with git diff.
