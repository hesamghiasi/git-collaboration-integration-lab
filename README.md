# Transfer integration lab

## What problem does the code solve?

When one customer sends money to another, the amount leaving the sender’s account can differ from the amount reaching the recipient. The accounts may use different currencies, and the service may quote a fee. Before changing either balance, the service must decide whether the payment can go ahead. Afterwards, each customer needs a statement in their own currency.

This Java library models those decisions in memory. It processes one request at a time, uses `BigDecimal` for money and takes the business date from the request. It needs no database, live exchange rates or external payment network.

## How the application works

The caller registers accounts in [Accounts](src/main/java/lab/Accounts.java) and submits a [Transfer](src/main/java/lab/Transfer.java) to [TransferService.process](src/main/java/lab/TransferService.java). The service looks up both accounts, checks the amount and transfer limit, calculates the fee and recipient credit, and checks the sender’s balance. On success it updates both accounts and saves the transfer in history. A [Statement](src/main/java/lab/Statement.java) turns that history into a list of movements for one account and date range.

### Example — sending 100.00 USD

Suppose the sender starts with 5,000.00 USD. The two rows show separate payments from that same starting balance.

| Route | Fee quoted | Sender’s closing balance | Recipient receives |
| --- | ---: | ---: | ---: |
| Domestic, USD to USD | 1.00 USD | 4,900.00 USD | 100.00 USD |
| International, USD to EUR | 1.00 USD | 4,900.00 USD | 84.00 EUR |

**Why does the sender keep 4,900.00 USD?** The application calculates a 1% fee but deducts only the requested amount. It also uses 0.84 for both exchange directions and truncates fees and converted amounts to two decimal places. These examples describe the current implementation. The [open issues](https://github.com/hesamghiasi/git-collaboration-integration-lab/issues) describe the intended changes.

## Terms used in the code

### Accounts and requests

| Term | Meaning |
| --- | --- |
| Customer and account | A customer owns one or more accounts. Each account has an ID, a currency, a balance and an active flag. Freezing an account clears the flag, but the application does not check it during processing. |
| Source and target | The source is the sender’s account. The target is the recipient’s account. |
| Transfer | A payment request with a caller-supplied ID, two account IDs, an amount, a route and a date. The same object also holds the result. |
| Business date | The date supplied by the caller, used to group payments and select statement entries. |
| Route | `DOMESTIC` credits the requested amount directly. `INTERNATIONAL` calls the currency converter. The caller chooses the route and the application does not validate that choice against the currencies. |

### Money and settlement

| Term | Meaning |
| --- | --- |
| Principal | The amount the sender requests, expressed in the source currency before fees. |
| Transfer limit | The largest permitted principal for one payment. The application accepts exactly 1,000 source currency units and has no daily total. |
| Commission or fee | The price quoted for processing a transfer, expressed in the source currency. |
| Exchange rate | The number of target currency units credited per source currency unit. The converter leaves the amount unchanged when currencies match. |
| Quote | The fee and expected recipient credit stored on the transfer before the funds check. A quote can exist even if the transfer fails. |
| Settlement | The actual balance changes. A debit reduces the source balance and a credit increases the target balance. |

### Outcomes and records

| Term | Meaning |
| --- | --- |
| Status | A transfer starts as `NEW`. A successful payment becomes `COMPLETED`. A business refusal becomes `REJECTED`. The application does not prevent submitting the same object again. |
| Rejection reason | `INVALID` means the principal is zero or negative, `LIMIT` means it exceeds the ceiling, and `FUNDS` means the sender cannot cover the debit. |
| Audit log | A sequence of text messages written just before balances change. A “Sending” message alone does not confirm completion. |
| History | The service’s list of completed transfers. It holds references to the original objects and supports lookup by account or date. |
| Statement | A view of completed movements for one account over an inclusive date range. Each line identifies the counterparty, meaning the account on the other side of the payment. |
| Net movement | Total incoming credits minus total outgoing debits over the period. It excludes the opening balance. |

## Main flows

### 1. How the service decides whether to pay

[TransferService](src/main/java/lab/TransferService.java) has separate domestic and international methods. The diagram combines their repeated checks and shows where the credit calculation differs.

```mermaid
flowchart TD
    Start["Process a new transfer"] --> Lookup{"Both accounts found?"}
    Lookup -->|No| Error["Throw IllegalArgumentException"]
    Lookup -->|Yes| Positive{"Positive principal?"}
    Positive -->|No| Invalid["Reject with INVALID"]
    Positive -->|Yes| Limit{"Within the 1,000 limit?"}
    Limit -->|No| Over["Reject with LIMIT"]
    Limit -->|Yes| Fee["Calculate commission"]
    Fee --> Route{"Route?"}
    Route -->|Domestic| Same["Credit equals principal"]
    Route -->|International| FX["Calculate credit with Exchange.convert"]
    Same --> Quote["Store fee and credit on Transfer"]
    FX --> Quote
    Quote --> Funds{"Balance covers principal?"}
    Funds -->|No| Short["Reject with FUNDS"]
    Funds -->|Yes| Pay["Settle the payment"]
```

A rejection returns the transfer with a reason and leaves both balances unchanged. An unknown account takes a different path. The service throws an exception and a fresh transfer stays `NEW`. Neither path adds a history row or an audit message.

### 2. What happens after the funds check passes

Both routes follow this sequence. The audit message comes before the debit, while the history entry comes after completion.

```mermaid
sequenceDiagram
    participant Caller
    participant S as TransferService
    participant A as Audit
    participant From as Source account
    participant To as Target account
    participant T as Transfer
    participant H as History
    Caller->>S: process(transfer)
    Note over S,T: Checks pass and the quote is stored
    S->>A: log route and transfer ID
    S->>From: debit(principal)
    S->>To: credit(quoted credit)
    S->>T: status(COMPLETED)
    S->>H: append(transfer)
    S-->>Caller: Return the same transfer
```

### 3. How a statement is built

[Statement](src/main/java/lab/Statement.java) rejects a date range whose end precedes its start. For a valid range, it reads [History](src/main/java/lab/History.java) once and builds a list of lines in processing order.

```mermaid
flowchart TD
    Query["Find transfers involving this account"] --> More{"Another transfer?"}
    More -->|Yes| Include{"Completed and within both dates?"}
    Include -->|No| More
    Include -->|Yes| Side{"Is this the source account?"}
    Side -->|Yes| Debit["Add a negative line for the principal"]
    Side -->|No| Credit["Add a positive line for the credited amount"]
    Debit --> More
    Credit --> More
    More -->|No| Summary["Use the lines to calculate incoming, outgoing and net"]
```

For the international example, the sender’s statement shows −100.00 USD and the recipient’s shows +84.00 EUR. Each statement uses only its own account currency.

## Run the tests

With JDK 17 and Maven 3.9 installed, run the following command from the repository root.

```sh
mvn clean test
```

The JUnit tests exercise the library directly. [Fixtures](src/test/java/lab/Fixtures.java) creates the accounts and sample payments. [TransferTest.crossBorderReceipt](src/test/java/lab/TransferTest.java) checks the international example above.
