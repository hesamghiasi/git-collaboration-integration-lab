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

**Why does the sender keep 4,900.00 USD?** The starter calculates a 1% fee but deducts only the requested amount. It also uses 0.84 for both exchange directions and truncates fees and converted amounts to two decimal places. These examples describe the current implementation. The [open issues](https://github.com/hesamghiasi/git-collaboration-integration-lab/issues) describe the intended changes.

## Run the tests

With JDK 17 and Maven 3.9 installed, run the following command from the repository root.

```sh
mvn clean test
```

The JUnit tests exercise the library directly. [Fixtures](src/test/java/lab/Fixtures.java) creates the accounts and sample payments. [TransferTest.crossBorderReceipt](src/test/java/lab/TransferTest.java) checks the international example above.
