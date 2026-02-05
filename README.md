# Rewards Service

Spring Boot REST API that calculates customer reward points for the last three months of transactions.

## Requirements
- Java 17
- Maven (or use the Maven wrapper)

## Run the app

Start the app with the Maven wrapper:

```bash
./mvnw spring-boot:run
or mvn spring-boot:run
```

Once the app is running, you can access the API docs (Swagger UI) in your browser:

http://localhost:8080/

or direct Swagger URL:

http://localhost:8080/swagger-ui/index.html


## Endpoints

- `GET /api/rewards` - rewards for all customers
- `GET /api/rewards/{customerId}` - rewards for a single customer
- `GET /api/rewards/{customerId}?month=YYYY-MM` - rewards for specific month
- `GET /api/transactions` - transaction list for the last three months

## Reward Rules

- 2 points for every dollar over $100
- 1 point for every dollar between $50 and $100

Example: `$120` -> `2 * 20 + 1 * 50 = 90` points

notes: data are map to h2 db

