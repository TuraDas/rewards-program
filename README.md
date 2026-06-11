# Retailer Rewards Program

A Spring Boot REST API that calculates customer reward points based on purchase transactions over the last 3 months.

## Business Rules

Customers earn points on each purchase using a tiered formula. Cents are truncated — only whole dollars count.

| Purchase Amount | Points Earned |
|---|---|
| $0 – $50 | 0 points |
| $51 – $100 | 1 point per dollar over $50 |
| Over $100 | 2 points per dollar over $100, plus 50 points |

**Example:** A $120 purchase earns 2 × (120 − 100) + 50 = **90 points**

The calculation window is configurable via `rewards.calculation.months` in `application.properties` (default: 3 months).

---

## Tech Stack

- Java 8, Spring Boot 2.7.18
- Spring Data JPA + H2 (in-memory database)
- JUnit 5, Mockito
- Swagger / OpenAPI (springdoc)
- Maven

---

## Project Structure

```
src/main/java/com/retailer/rewards/
├── config/
│   └── OpenApiConfig.java
├── controller/
│   └── RewardsController.java
├── dto/
│   ├── CustomerRewardSummary.java
│   └── ErrorResponse.java
├── entity/
│   └── Transaction.java
├── exception/
│   ├── CustomerNotFoundException.java
│   ├── InvalidTransactionAmountException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   └── TransactionRepository.java
├── service/
│   ├── RewardsService.java
│   └── RewardsServiceImpl.java
├── util/
│   └── RewardsCalculator.java
└── RewardsApplication.java

src/main/resources/
├── application.properties
└── data.sql               (seed data — 6 customers, 24 transactions)

src/test/java/com/retailer/rewards/
├── controller/
│   └── RewardsControllerIntegrationTest.java
├── service/
│   └── RewardsServiceTest.java
├── util/
│   └── RewardsCalculatorTest.java
└── RewardsApplicationTests.java
```

---

## How to Run

**Prerequisites:** Java 8+, Maven 3.6+

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run
```

The app starts on **http://localhost:8080**

---

## API Endpoints

### GET /api/rewards
Returns reward summaries for all customers in the calculation window, sorted by customer ID.

**Response 200:**
```json
[
  {
    "customerId": "CUST001",
    "customerName": "Alice Johnson",
    "monthlyPoints": {
      "2026-04": 120,
      "2026-05": 250,
      "2026-06": 220
    },
    "totalPoints": 590
  }
]
```

### GET /api/rewards/{customerId}
Returns the reward summary for a specific customer.

**Response 404** (unknown customer):
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "No transactions found for customer with ID: UNKNOWN",
  "timestamp": "2026-06-10T12:00:00"
}
```

**Swagger UI:** http://localhost:8080/swagger-ui.html

---

## Database

H2 in-memory database, seeded from `data.sql` on startup.

**H2 Console:** http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:rewardsdb` | Username: `sa` | Password: *(empty)*

---

## Running Tests

```bash
mvn test
```

| Test Class | Type | What it covers |
|---|---|---|
| `RewardsCalculatorTest` | Unit | Points formula: all tiers, boundary values, null/negative validation |
| `RewardsServiceTest` | Unit (Mockito) | Service logic: grouping, aggregation, sorting, not-found handling |
| `RewardsControllerIntegrationTest` | Integration | Full HTTP stack: all 6 seeded customers, 3-month window, error responses |
| `RewardsApplicationTests` | Smoke | Context loads without errors |
