# API de Transacoes Bancarias

API RESTful em Spring Boot 3, PostgreSQL e Flyway para simular contas, depositos, transferencias e historico financeiro.

## Executar

1. Suba o banco:
   ```bash
   docker compose up -d postgres
   ```
2. Execute a API:
   ```bash
   mvn spring-boot:run
   ```
   No Windows, instale o Maven 3.9+ e execute o mesmo comando no PowerShell.

A API fica em `http://localhost:8080`.

## Endpoints

- `POST /api/accounts` abre uma conta com `ownerName` e `document`.
- `GET /api/accounts/{id}` consulta saldo e dados da conta.
- `POST /api/accounts/{id}/deposits` registra deposito com `amount`.
- `POST /api/transfers` transfere com `sourceAccountId`, `destinationAccountId` e `amount`.
- `GET /api/accounts/{id}/transactions` consulta o historico.

Transferencias usam transacao ACID, lock pessimista nas contas e validacao de saldo antes da persistencia do movimento.
