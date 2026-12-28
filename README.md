# Banking Transactions API

A Java 17 and Spring Boot REST API that moves funds between PostgreSQL accounts. The central question is what happens when two requests transfer money in opposite directions at the same time.

[Interactive browser simulation](https://raw.githack.com/Carlosjunior4/banking-transactions-api/main/docs/index.html) · [CI runs](https://github.com/Carlosjunior4/banking-transactions-api/actions/workflows/ci.yml) · [Tests](src/test/java/br/com/transacoes/transaction/TransactionServiceTest.java) · [Transfer service](src/main/java/br/com/transacoes/transaction/TransactionService.java)

## Concurrency model

Both requests lock the lower UUID first, regardless of payment direction. This avoids circular lock acquisition for that pair. The service checks available funds under lock and writes the debit, credit and history entry in one transaction. Read-only account lookups use ordinary queries.

```mermaid
flowchart LR
  A[Validate amount and account IDs] --> B[Lock both rows in UUID order]
  B --> C{Enough funds?}
  C -->|Yes| D[Debit and credit]
  D --> E[Save history and commit]
  C -->|No| F[Reject and roll back]
```

## Local walkthrough

Start with an empty development database. Use Docker Compose, JDK 17, Maven 3.9+, curl and jq. Flyway applies migrations at startup.

```bash
docker compose up -d --wait
mvn spring-boot:run
```

In another Bash terminal run the following example with synthetic documents.

```bash
api=http://localhost:8080/api
post() { curl -fsS "$api/$1" -H 'Content-Type: application/json' -d "$2"; }
a=$(post accounts '{"ownerName":"Ada","document":"11111111111"}' | jq -r .id)
b=$(post accounts '{"ownerName":"Grace","document":"22222222222"}' | jq -r .id)
post "accounts/$a/deposits" '{"amount":100.00}'
post transfers "{\"sourceAccountId\":\"$a\",\"destinationAccountId\":\"$b\",\"amount\":35.25}"
curl -s "$api/accounts/$a"
curl -s "$api/accounts/$b"
curl -s "$api/accounts/$a/transactions"
```

Expect balances of 64.75 and 35.25. The sender has two history entries. Try another transfer of 100 to verify that rejection leaves both balances intact. Documents are unique and must contain 11 or 14 digits.

## Reading a statement

For a long history, request one page at a time. The original transactions URL
still returns a list. The statement includes both sides of a transfer and uses
the transaction ID to break ties when timestamps match.

```bash
curl -fsS "$api/accounts/$a/statement?page=0&size=1" | jq '{entries,hasNext}'
```

After the walkthrough the sender has another page. The receiver does not.
Pages start at zero and default to 20 rows (maximum 100). A new posting can
shift later pages, so refresh from page zero after a deposit or transfer.

## Verification

Run `mvn -Dtest=TransactionServiceTest test` for isolated service tests. Run `mvn verify` against a disposable PostgreSQL database for the full suite. The integration test commits synthetic accounts to exercise independent read transactions. Override `DATABASE_URL`, `DATABASE_USERNAME` and `DATABASE_PASSWORD` to select the database.

This educational API has no access control. Use synthetic data and keep it on a development machine.
