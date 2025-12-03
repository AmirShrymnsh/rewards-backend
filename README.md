# Rewards Backend System

A complete Spring Boot backend application that simulates an AIR-MILES style rewards system. This system allows users to earn and redeem points through partner businesses, with full transaction history and balance tracking.

## Tech Stack

- **Java 17** (LTS)
- **Spring Boot 3.2.0**
- **Spring Web** - REST API
- **Spring Data JPA** - Database persistence
- **Spring Validation** - Request validation
- **PostgreSQL** - Production database
- **H2** - In-memory database for testing
- **Maven** - Build tool
- **JUnit 5 + Mockito** - Testing framework
- **SpringDoc OpenAPI** - API documentation (Swagger)

## Prerequisites

- Java 17 or higher
- Maven 3.6+ (or use Maven wrapper)
- Docker and Docker Compose (optional, for containerized deployment)
- PostgreSQL 12+ (if running locally without Docker)

## Project Structure

```
src/main/java/com/example/rewards/
├── Application.java                 # Main Spring Boot application
├── config/
│   └── SwaggerConfig.java          # OpenAPI/Swagger configuration
├── controller/
│   ├── UserController.java         # User endpoints
│   ├── PartnerController.java      # Partner endpoints
│   └── AccountController.java      # Points/transactions endpoints
├── dto/
│   ├── UserRequest.java, UserResponse.java
│   ├── PartnerRequest.java, PartnerResponse.java
│   ├── EarnRequest.java, RedeemRequest.java
│   ├── TransactionResponse.java
│   └── BalanceResponse.java
├── model/
│   ├── User.java
│   ├── Partner.java
│   ├── Account.java
│   ├── Transaction.java
│   └── TransactionType.java
├── repository/
│   ├── UserRepository.java
│   ├── PartnerRepository.java
│   ├── AccountRepository.java
│   └── TransactionRepository.java
├── service/
│   ├── UserService.java
│   ├── PartnerService.java
│   └── RewardsService.java
└── exception/
    ├── GlobalExceptionHandler.java
    ├── NotFoundException.java
    ├── InsufficientBalanceException.java
    └── DuplicateTransactionException.java
```

## Running the Application

### Option 1: Run Locally with Maven

1. **Start PostgreSQL** (if not using Docker):
   ```bash
   # Create database
   createdb rewardsdb
   # Or use psql:
   psql -U postgres -c "CREATE DATABASE rewardsdb;"
   ```

2. **Update database credentials** in `src/main/resources/application.properties` if needed.

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

   The application will start on `http://localhost:8080`

### Option 2: Run with Docker Compose

1. **Build and start all services**:
   ```bash
   docker-compose up --build
   ```

   This will:
   - Start PostgreSQL container
   - Build the Spring Boot application
   - Start the application container
   - Wait for PostgreSQL to be healthy before starting the app

2. **View logs**:
   ```bash
   docker-compose logs -f app
   ```

3. **Stop services**:
   ```bash
   docker-compose down
   ```

   To also remove volumes (database data):
   ```bash
   docker-compose down -v
   ```

## API Endpoints

### Base URL
```
http://localhost:8080/api/v1
```

### Users

#### Create User
```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Amir Ali",
    "email": "amir@example.com"
  }'
```

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Amir Ali",
  "email": "amir@example.com",
  "createdAt": "2024-01-15T10:30:00"
}
```

#### Get User by ID
```bash
curl -X GET http://localhost:8080/api/v1/users/{userId}
```

### Partners

#### Create Partner
```bash
curl -X POST http://localhost:8080/api/v1/partners \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Shell",
    "code": "SHELL"
  }'
```

**Response (201 Created):**
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440000",
  "name": "Shell",
  "code": "SHELL",
  "createdAt": "2024-01-15T10:35:00"
}
```

#### List All Partners
```bash
curl -X GET http://localhost:8080/api/v1/partners
```

### Points & Transactions

#### Award Points (Earn)
```bash
curl -X POST http://localhost:8080/api/v1/users/{userId}/earn \
  -H "Content-Type: application/json" \
  -d '{
    "partnerId": "660e8400-e29b-41d4-a716-446655440000",
    "amount": 200,
    "clientTransactionId": "txn-1234",
    "description": "Points for purchase #1234"
  }'
```

**Response (200 OK):**
```json
{
  "transactionId": "770e8400-e29b-41d4-a716-446655440000",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "partnerId": "660e8400-e29b-41d4-a716-446655440000",
  "partnerName": "Shell",
  "type": "EARN",
  "amount": 200,
  "description": "Points for purchase #1234",
  "timestamp": "2024-01-15T10:40:00",
  "newBalance": 200
}
```

**Note:** The `clientTransactionId` is optional. If provided and a transaction with the same ID already exists for the user, the existing transaction is returned (idempotency).

#### Redeem Points
```bash
curl -X POST http://localhost:8080/api/v1/users/{userId}/redeem \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100,
    "description": "Redeemed for reward #A1"
  }'
```

**Response (200 OK):**
```json
{
  "transactionId": "880e8400-e29b-41d4-a716-446655440000",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "partnerId": null,
  "partnerName": null,
  "type": "REDEEM",
  "amount": 100,
  "description": "Redeemed for reward #A1",
  "timestamp": "2024-01-15T10:45:00",
  "newBalance": 100
}
```

**Error Responses:**
- **400 Bad Request**: Invalid amount (must be positive)
- **409 Conflict**: Insufficient balance

#### Get Balance
```bash
curl -X GET http://localhost:8080/api/v1/users/{userId}/balance
```

**Response (200 OK):**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "balance": 100
}
```

#### Get Transaction History (Paginated)
```bash
curl -X GET "http://localhost:8080/api/v1/users/{userId}/transactions?page=0&size=20"
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "transactionId": "880e8400-e29b-41d4-a716-446655440000",
      "userId": "550e8400-e29b-41d4-a716-446655440000",
      "partnerId": null,
      "partnerName": null,
      "type": "REDEEM",
      "amount": 100,
      "description": "Redeemed for reward #A1",
      "timestamp": "2024-01-15T10:45:00",
      "newBalance": 100
    },
    {
      "transactionId": "770e8400-e29b-41d4-a716-446655440000",
      "userId": "550e8400-e29b-41d4-a716-446655440000",
      "partnerId": "660e8400-e29b-41d4-a716-446655440000",
      "partnerName": "Shell",
      "type": "EARN",
      "amount": 200,
      "description": "Points for purchase #1234",
      "timestamp": "2024-01-15T10:40:00",
      "newBalance": 200
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 2,
  "totalPages": 1
}
```

## API Documentation (Swagger)

Once the application is running, access the interactive API documentation at:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Unit Tests Only
```bash
mvn test -Dtest=*Test
```

### Run Integration Tests Only
```bash
mvn test -Dtest=*IntegrationTest
```

### Run with Coverage
```bash
mvn test jacoco:report
```

## Database Schema

The application uses the following database schema:

### Users Table
- `id` (UUID, Primary Key)
- `name` (VARCHAR, NOT NULL)
- `email` (VARCHAR, UNIQUE, NOT NULL)
- `created_at` (TIMESTAMP)

### Partners Table
- `id` (UUID, Primary Key)
- `name` (VARCHAR, NOT NULL)
- `code` (VARCHAR, UNIQUE, NOT NULL)
- `created_at` (TIMESTAMP)

### Accounts Table
- `id` (UUID, Primary Key)
- `user_id` (UUID, Foreign Key to users, UNIQUE)
- `balance` (BIGINT, NOT NULL, default 0)
- `created_at` (TIMESTAMP)

### Transactions Table
- `id` (UUID, Primary Key)
- `user_id` (UUID, Foreign Key to users)
- `partner_id` (UUID, Foreign Key to partners, nullable)
- `type` (ENUM: EARN, REDEEM)
- `amount` (BIGINT, NOT NULL)
- `client_txn_id` (VARCHAR, nullable) - for idempotency
- `description` (TEXT)
- `created_at` (TIMESTAMP)

**Indexes:**
- `idx_user_client_txn` on `(user_id, client_txn_id)` - for idempotency checks
- `idx_user_created` on `(user_id, created_at)` - for transaction history queries

## Business Rules

1. **Earning Points**: Increases account balance
2. **Redeeming Points**: Decreases balance only if sufficient balance exists
3. **Idempotency**: The `/earn` endpoint accepts an optional `clientTransactionId`. If a transaction with the same `clientTransactionId` already exists for the user, the existing transaction is returned without creating a duplicate.
4. **Account Creation**: An account is automatically created when a user is created (with zero balance)
5. **Transaction History**: Ordered by `created_at` descending (newest first)

## Error Handling

The application uses a global exception handler that returns JSON error responses:

- **400 Bad Request**: Validation errors, invalid input
- **404 Not Found**: Resource not found (user, partner, etc.)
- **409 Conflict**: Business rule violations (insufficient balance, duplicate email/code)
- **500 Internal Server Error**: Unexpected errors

Example error response:
```json
{
  "status": 404,
  "message": "User not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "timestamp": "2024-01-15T10:50:00"
}
```

## Design Decisions

1. **No Lombok**: Chosen for portability and clarity. All getters/setters are explicit.

2. **Manual DTO Mapping**: Simple manual mapping is used instead of MapStruct for simplicity and to avoid additional dependencies.

3. **UUID Primary Keys**: Used for all entities to avoid ID enumeration attacks and support distributed systems.

4. **BigInteger for Points**: Points are stored as `BIGINT` (Long in Java) to support large point values.

5. **Transactional Services**: All service methods that modify data are marked with `@Transactional` to ensure data consistency.

6. **Idempotency Implementation**: Uses `clientTransactionId` with a database index for efficient duplicate detection.

7. **Pagination**: Transaction history uses Spring Data's pagination for efficient large dataset handling.

## Authentication (Placeholder)

Currently, the application has no authentication. To add authentication:

1. **API Key Authentication**: Add a filter/interceptor to check for an API key header:
   ```java
   @Component
   public class ApiKeyFilter implements Filter {
       @Override
       public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
           // Check X-API-Key header
           // Validate against configured API keys
       }
   }
   ```

2. **JWT Authentication**: Integrate Spring Security with JWT tokens for user authentication.

3. **OAuth2**: Use Spring Security OAuth2 for third-party authentication.

## Scaling Improvements

1. **Caching**: Add Redis for caching frequently accessed data (user balances, partner info)
2. **Read Replicas**: Use database read replicas for transaction history queries
3. **Event Sourcing**: Consider event sourcing for transaction history at scale
4. **Message Queue**: Use Kafka/RabbitMQ for async point processing
5. **Rate Limiting**: Add rate limiting to prevent abuse
6. **Monitoring**: Integrate with Prometheus/Grafana for metrics
7. **Distributed Tracing**: Add Zipkin/Jaeger for request tracing

## Troubleshooting

### Database Connection Issues
- Verify PostgreSQL is running: `pg_isready`
- Check database credentials in `application.properties`
- Ensure database exists: `psql -l | grep rewardsdb`

### Port Already in Use
- Change port in `application.properties`: `server.port=8081`
- Or stop the process using port 8080

### Docker Issues
- Ensure Docker daemon is running
- Check logs: `docker-compose logs`
- Rebuild: `docker-compose up --build --force-recreate`

## License

This project is provided as-is for educational and demonstration purposes.

## Contact

For questions or issues, please refer to the API documentation or check the Swagger UI at `/swagger-ui.html`.

