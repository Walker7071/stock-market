# Stock Market Simulation Service

[![CI](https://github.com/Walker7071/stock-market/actions/workflows/ci.yml/badge.svg)](https://github.com/Walker7071/stock-market/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

A highly available REST API that simulates stock trading between a **bank** and any number of **wallets**.
The service runs as two independent instances behind an Nginx load balancer and keeps working when one of them is killed.

## Architecture

```
                 ┌──────────────┐
   client ─────▶ │ Nginx (LB)   │  round-robin, retries on the other node
                 └───┬──────┬───┘
                     │      │
              ┌──────▼─┐  ┌─▼──────┐
              │  app1  │  │  app2  │   Spring Boot 3, Java 21
              └──────┬─┘  └─┬──────┘
                     └──┬───┘
                 ┌──────▼───────┐
                 │  PostgreSQL  │   bank, wallets, audit log
                 └──────────────┘
```

| Component | Role |
|---|---|
| **Nginx** | Single entry point. Distributes traffic round-robin and retries a request on the healthy node when one fails (`proxy_next_upstream`). |
| **app1 / app2** | Two identical stateless Spring Boot instances. All state lives in the database, so any instance can serve any request. |
| **PostgreSQL** | Shared state: bank stock, wallets and the audit log. |

### Layers

The code follows a layered structure so that business rules do not depend on HTTP or on persistence:

```
com.stockmarket
├── api             REST controller, DTOs, global exception handler
├── application     StockMarketService (business logic, transactions)
├── domain          JPA entities: BankStock, Wallet, WalletStock, AuditLog
└── infrastructure  Spring Data JPA repositories
```

## Design decisions

- **High availability.** Because the instances are stateless and share one database, killing one node does not lose data.
  `POST /chaos` terminates the instance that handled the request, and Nginx sends subsequent traffic to the other one.
- **Concurrency safety.** Entities that hold a quantity (`BankStock`, `WalletStock`) carry a `@Version` field
  (**optimistic locking**). If two instances try to buy the last share at the same moment, one transaction wins and the other
  fails instead of overwriting it, so stock can never be double-spent.
- **Atomic trades.** Every trade runs in a single `@Transactional` method: the bank quantity, the wallet quantity and the audit log entry
  are committed together or not at all.
- **Audit log.** Only successful operations are logged, in order of occurrence.

## How to run

The only requirement is **Docker** with Docker Compose. It works on Windows, Linux and macOS (x64 and arm64).

```bash
# Linux / macOS
chmod +x start.sh
./start.sh 8080
```

```cmd
:: Windows
.\start.bat 8080
```

The API is then available at `http://localhost:8080`. The first start takes a minute (images are built) and Nginx answers `502`
until both application nodes are up, so give it a few seconds. To stop everything: `docker compose down -v`.

## API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/wallets/{wallet_id}/stocks/{stock_name}` | Buy or sell **one** share. Body: `{"type": "BUY"}` or `{"type": "SELL"}`. The wallet is created on first use. |
| `GET` | `/wallets/{wallet_id}` | Current state of a wallet. |
| `GET` | `/wallets/{wallet_id}/stocks/{stock_name}` | Quantity of one stock in a wallet. |
| `GET` | `/stocks` | Current state of the bank. |
| `POST` | `/stocks` | Replace the state of the bank. |
| `GET` | `/log` | Whole audit log (successful operations only). |
| `POST` | `/chaos` | Kills the instance that serves the request (that one request gets a `502`; the next ones are served by the other node). |

Status codes: `200` on success, `404` for an unknown stock or wallet, `400` when the bank or the wallet has no shares left to trade.

### Example session

```bash
# 1. Put some shares into the bank
curl -X POST localhost:8080/stocks -H 'Content-Type: application/json' \
     -d '{"stocks":[{"name":"AAPL","quantity":10},{"name":"TSLA","quantity":5}]}'

# 2. Buy one AAPL share into wallet "alice"
curl -X POST localhost:8080/wallets/alice/stocks/AAPL -H 'Content-Type: application/json' \
     -d '{"type":"BUY"}'

# 3. Check the wallet and the bank
curl localhost:8080/wallets/alice
curl localhost:8080/stocks

# 4. Kill one instance and keep using the service
curl -X POST localhost:8080/chaos
curl localhost:8080/log
```

## Tests

Business logic is covered by unit tests written with **JUnit 5** and **Mockito** (buying, selling, missing stock,
empty bank, empty wallet, wallet auto-creation).

```bash
./mvnw test
```

Tests also run automatically on every push through GitHub Actions.

## Tech stack

- **Java 21**, **Spring Boot 3** (Web, Data JPA), Lombok
- **PostgreSQL 15**
- **Docker** and **Docker Compose** (multi-architecture images)
- **Nginx** (load balancing)
- **JUnit 5** and **Mockito**
