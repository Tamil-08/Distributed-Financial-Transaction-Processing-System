# Distributed Financial Transaction Processing System

I built this project to understand how financial transactions can be processed across multiple services while maintaining consistency between account balances.

The system uses Spring Boot and MySQL to manage accounts and coordinate transfers through the Two-Phase Commit (2PC) approach.

## Tech Stack

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA and Hibernate
- MySQL 8
- Maven
- JUnit 5 and Mockito

## Architecture

The project is divided into three Spring Boot services.

| Service | Port | Database |
|---|---:|---|
| Account Service | 8081 | financial_db |
| Transaction Service | 8082 | financial_db |
| Coordinator Service | 8083 | coordinator_db |

Each service has its own responsibility:

- **Account Service:** Creates accounts, validates account details, and retrieves account information.
- **Transaction Service:** Handles transaction preparation, balance reservation, commit, and abort operations.
- **Coordinator Service:** Coordinates the distributed transaction process and tracks its status.

## How the Transaction Works

I implemented a Two-Phase Commit workflow to coordinate transfers.

**1. Prepare phase**

- The client sends a transfer request to the Coordinator Service.
- The coordinator creates a unique transaction reference.
- The Transaction Service checks the accounts and available balance.
- The sender's amount is reserved.
- The participant records the transaction as PREPARED.

**2. Commit phase**

- The coordinator records the COMMITTING state.
- It requests the participant to commit the transaction.
- The sender's balance is debited and the receiver's balance is credited.
- The transaction status is updated to COMMITTED.

If preparation fails, the coordinator records an abort outcome.

## Database Design

I used two MySQL databases to separate participant transaction data from coordinator records.

**financial_db**

- `accounts` – account details, balances, and reserved balances.
- `prepared_transactions` – prepared transaction details and status.
- `transactions` – transaction records.

**coordinator_db**

- `distributed_transactions` – coordinator transaction references, statuses, and audit history.

## Project Structure

```text
Distributed-Financial-Transaction-Processing-System/
│
├── account-service/
│   └── account-service/
│       ├── src/
│       └── pom.xml
│
├── transaction-service/
│   └── transaction-service/
│       ├── src/
│       └── pom.xml
│
├── coordinator-service/
│   ├── src/
│   └── pom.xml
│
├── .gitignore
├── LICENSE
└── README.md
```

## Running the Project

### Requirements

- JDK 21
- MySQL 8
- Git

Create the databases in MySQL:

```sql
CREATE DATABASE financial_db;
CREATE DATABASE coordinator_db;
```

Set your database password as an environment variable.

**Linux / GitHub Codespaces**

```bash
export DB_PASSWORD='your_mysql_password'
```

**Windows PowerShell**

```powershell
$env:DB_PASSWORD = "your_mysql_password"
```

Make sure all three services use the environment variable in their `application.properties` files:

```properties
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
```

### Start the services

Run each service in a separate terminal.

**Account Service**

```bash
cd account-service/account-service
./mvnw spring-boot:run
```

**Transaction Service**

```bash
cd transaction-service/transaction-service
./mvnw spring-boot:run
```

**Coordinator Service**

```bash
cd coordinator-service
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## API Endpoints

### Account Service

| Method | Endpoint |
|---|---|
| POST | `/api/accounts` |
| GET | `/api/accounts/{accountNumber}` |

### Transaction Service

| Method | Endpoint |
|---|---|
| POST | `/api/transactions/prepare` |
| GET | `/api/transactions/status/{transactionReference}` |
| POST | `/api/transactions/commit/{transactionReference}` |
| POST | `/api/transactions/abort/{transactionReference}` |

### Coordinator Service

| Method | Endpoint |
|---|---|
| POST | `/api/coordinator/transfer` |
| POST | `/api/coordinator/recover/{id}` |

## Testing

I added unit tests using JUnit 5 and Mockito.

The latest successful test runs were:

| Service | Tests | Failures |
|---|---:|---:|
| Account Service | 6 | 0 |
| Transaction Service | 15 | 0 |
| Coordinator Service | 4 | 0 |
| **Total** | **25** | **0** |

Run the tests using:

```bash
./mvnw test
```

Run this command from each service's Maven project directory.

## Reliability and Recovery

I added pessimistic database locking to protect concurrent account updates. Account locks are acquired in alphabetical order to reduce the risk of deadlocks.

The coordinator also has a recovery endpoint that checks participant transaction status and attempts selected recovery actions.

The project currently includes basic timestamped transaction status history.

## Future Improvements

There are several areas I would like to improve further:

- Automated deadlock detection and retry.
- Database replication and failover.
- More comprehensive crash-recovery testing.
- Append-only, tamper-resistant audit logging.
- Fraud detection.
- Performance and load testing.

These are planned improvements rather than completed features.

## What I Learned

Working on this project helped me understand Spring Boot microservices, REST API development, database transactions, concurrency control, distributed transaction coordination, and unit testing.

It also gave me practical experience with the challenges of keeping financial data consistent across multiple services.

---

**Project:** Distributed Financial Transaction Processing System  
**Backend:** Java and Spring Boot  
**Database:** MySQL
