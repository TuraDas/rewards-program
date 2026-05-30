# Retailer Rewards Program

A Spring Boot REST API that calculates customer loyalty reward points from purchase transaction history.

---

## Rewards Formula

| Purchase amount | Points earned |
|---|---|
| ≤ $50 | 0 points |
| $51 – $100 | 1 point per dollar above $50 |
| > $100 | 2 points per dollar above $100, **plus** 50 points for the $50–$100 band |

Fractional dollars (cents) are truncated before applying the formula.

**Examples**

| Purchase | Calculation | Points |
|---|---|---|
| $70 | 1 × (70 − 50) | 20 |
| $100 | 1 × (100 − 50) | 50 |
| $120 | 2 × (120 − 100) + 50 | 90 |
| $150 | 2 × (150 − 100) + 50 | 150 |
| $250 | 2 × (250 − 100) + 50 | 350 |

The months shown in each response are derived dynamically from the transaction dates — no month values are hardcoded anywhere in the application.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 8 |
| Framework | Spring Boot 2.7.18 |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (in-memory, auto-created on startup) |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Build | Apache Maven |

---

## Project Structure

```
rewards-program/
├── src/
│   ├── main/
│   │   ├── java/com/retailer/rewards/
│   │   │   ├── RewardsApplication.java          # Application entry point
│   │   │   ├── config/
│   │   │   │   └── DataInitializer.java         # Seeds sample data on startup
│   │   │   ├── controller/
│   │   │   │   └── RewardsController.java       # REST endpoints
│   │   │   ├── entity/
│   │   │   │   └── Transaction.java             # JPA entity
│   │   │   ├── exception/
│   │   │   │   ├── CustomerNotFoundException.java
│   │   │   │   ├── GlobalExceptionHandler.java  # @RestControllerAdvice
│   │   │   │   └── InvalidTransactionAmountException.java
│   │   │   ├── model/
│   │   │   │   ├── CustomerRewardSummary.java   # API response model
│   │   │   │   └── ErrorResponse.java           # Error response model
│   │   │   ├── repository/
│   │   │   │   └── TransactionRepository.java  # Spring Data JPA repository
│   │   │   └── service/
│   │   │       ├── RewardsService.java          # Service interface
│   │   │       └── RewardsServiceImpl.java      # Business logic
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/retailer/rewards/
│           ├── RewardsApplicationTests.java     # Context load test
│           ├── controller/
│           │   └── RewardsControllerIntegrationTest.java
│           └── service/
│               └── RewardsServiceTest.java      # Unit tests (Mockito)
├── .gitignore
├── pom.xml
└── README.md
```

---

## Getting Started

### Prerequisites

- Java 8 or higher
- Apache Maven 3.6+

### Build

```bash
mvn clean package
```

### Run

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

The H2 in-memory database is created automatically on startup and pre-loaded with sample data by `DataInitializer`. No external database setup is required.

---

## API Endpoints

### Get all customers' rewards

```
GET /api/rewards
```

Returns the reward summary for every customer in the system, sorted by customer ID.

**Sample response**

```json
[
  {
    "customerId": "CUST001",
    "customerName": "Alice Johnson",
    "monthlyPoints": {
      "2024-01": 120,
      "2024-02": 250,
      "2024-03": 220
    },
    "totalPoints": 590
  },
  {
    "customerId": "CUST002",
    "customerName": "Bob Smith",
    "monthlyPoints": {
      "2024-01": 110,
      "2024-02": 65,
      "2024-03": 170
    },
    "totalPoints": 345
  }
]
```

---

### Get one customer's rewards

```
GET /api/rewards/{customerId}
```

Returns the reward summary for the specified customer.

**Path variable**

| Parameter | Description |
|---|---|
| `customerId` | The unique customer identifier (e.g., `CUST001`) |

**Sample response — 200 OK**

```json
{
  "customerId": "CUST001",
  "customerName": "Alice Johnson",
  "monthlyPoints": {
    "2024-01": 120,
    "2024-02": 250,
    "2024-03": 220
  },
  "totalPoints": 590
}
```

**Sample response — 404 Not Found**

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "No transactions found for customer with ID: XYZ",
  "timestamp": "2024-03-15T10:30:00"
}
```

---

## Sample Data

The `DataInitializer` seeds the following transactions on startup:

| Customer | Jan purchases | Feb purchases | Mar purchases | Total pts |
|---|---|---|---|---|
| Alice Johnson (CUST001) | $120, $80 | $200, $50 | $110, $150 | **590** |
| Bob Smith (CUST002) | $45, $130 | $90, $75 | $160 | **345** |
| Carol Williams (CUST003) | $55 | $100, $200 | $30, $95 | **350** |
| David Brown (CUST004) | $250 | $180, $65 | $110 | **645** |

---

## Running Tests

```bash
mvn test
```

The test suite includes:

- **`RewardsApplicationTests`** — verifies the Spring context loads without errors
- **`RewardsServiceTest`** — unit tests for the rewards formula covering all tiers, boundary values, fractional-dollar truncation, null input, and negative input
- **`RewardsControllerIntegrationTest`** — integration tests that start the full application and verify HTTP responses for all four customers, error handling (404), and response structure

---

## H2 Console

While the application is running, the H2 database console is available at:

```
http://localhost:8080/h2-console
```

| Setting | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:rewardsdb` |
| Username | `sa` |
| Password | *(leave blank)* |
