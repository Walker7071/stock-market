# Stock Market Simulation Service

## Architecture & High Availability
To satisfy the requirement of high availability (where killing one instance does not kill the product), the system is deployed using a containerized architecture with the following components:

* **Load Balancer (Nginx):** Acts as the primary entry point, distributing incoming traffic using the Round-Robin algorithm to the available application instances.
* **Application Nodes (`app1`, `app2`):** Two independent Spring Boot 3 instances running Java 21. If one instance is terminated via the `/chaos` endpoint, Nginx automatically routes subsequent traffic to the healthy instance.
* **Shared State (PostgreSQL):** A relational database used to store the state of the bank, wallets, and audit logs. It ensures data consistency across multiple application instances.
* **Concurrency Control:** Hibernate's `@Version` (Optimistic Locking) is implemented on entities to prevent race conditions (e.g., double-spending issues when two instances try to modify the exact same stock simultaneously).

## How to Run

The solution makes no assumptions about the host environment other than having **Docker** and **Docker Compose** installed. It supports all major operating systems (Windows, Linux, macOS) and architectures (arm64, x64).

You can start the application using a single command by specifying the desired port:

**For Windows (PowerShell / CMD):**
```cmd
.\start.bat 8080
```

**For Linux / macOS:**
```bash
chmod +x start.sh
./start.sh 8080
```

Once initialized, the API will be available at `http://localhost:PORT`.

## 📡 API Endpoints

The service implements the following REST endpoints:

* `POST /wallets/{wallet_id}/stocks/{stock_name}` - Simulates the buy/sell of a single stock. Body: `{ "type": "BUY" | "SELL" }`.
* `GET /wallets/{wallet_id}` - Returns the current state of a specific wallet.
* `GET /wallets/{wallet_id}/stocks/{stock_name}` - Returns the quantity of a specific stock in a specific wallet.
* `GET /stocks` - Returns the current state of the bank.
* `POST /stocks` - Sets the state of the bank.
* `GET /log` - Returns the entire audit log (successful operations only) in order of occurrence.
* `POST /chaos` - Kills the application instance that serves the request.

## 🛠️ Tech Stack
* **Java 21** & **Spring Boot 3** (Web, Data JPA)
* **PostgreSQL**
* **Docker & Docker Compose** (Multi-architecture support)
* **Nginx** (Load Balancing)
* **JUnit 5 & Mockito** (Unit Testing)