# Koins Fintech API

Welcome to the backend infrastructure for **Koins** — a robust, secure, and fully containerized fintech backend system built with Java and Spring Boot.

This project simulates core financial operations such as:

- User onboarding
- Wallet funding
- Loan processing
- Loan repayment tracking
- JWT authentication
- Payment gateway integration
- Async notifications
- Automated scheduled jobs

The application was built following clean architecture principles and production-style backend practices.

## Docker Support

The application is fully containerized using Docker and Docker Compose.

Services included:

- Spring Boot App
- MySQL Database
- RabbitMQ Broker

---

# Running Locally With Docker

## 1. Clone Repository

```bash
git clone <your-repository-url>
cd Koins-Backend
```

---

## 2. Build Project

```bash
mvn clean package -DskipTests
```

---

## 3. Start Containers

```bash
docker-compose up --build -d
```

---

## 4. Verify Running Containers

```bash
docker ps
```

---

## 5. Access Application

```text
http://localhost:8080
```

---

#  Database Initialization

Database schema is automatically initialized during startup.

##  Database Configuration

The database initialization is handled completely automatically by the Spring Boot lifecycle.
 When the Docker containers spin up, Spring Boot executes the included `schema.sql` file. 
 This ensures the exact table structures (including optimized `BINARY(16)` types for UUIDs) are created fresh, preventing schema mismatch errors.
Data persistence is maintained via Docker volumes. To wipe the database clean and start fresh, simply run `docker-compose down -v`.
 
 
 ## Swagger API Documentation

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

You can:

- View all endpoints
- Test APIs directly
- Authenticate with JWT
- Inspect request/response payloads

---

#  RabbitMQ Management Dashboard

RabbitMQ dashboard:

```text
http://localhost:15672
```

Default credentials:

```text
Username: guest
Password: guest
```

---

#  Unit Testing

Implemented using:

- JUnit 5
- Mockito

Critical service tests include:

- Loan validation
- Loan approval workflow
- Wallet funding validation

Run tests:

```bash
mvn test
```

---

---

# Features

## Authentication & Security

- JWT-based authentication
- Stateless session management
- BCrypt password encryption
- Role-based authorization (ADMIN / USER)
- Secure protected endpoints
- OTP password recovery flow
- Resend OTP functionality
- Input validation
- Centralized exception handling

---

##  User Management

- User signup
- User login/logout
- Profile update
- Password recovery
- Automatic wallet creation after signup

---

##  Wallet Management

- Wallet auto-created on registration
- Wallet funding via simulated Paystack integration
- Strict wallet balance validation
- Prevents negative balances
- Full transaction logging
- Wallet balance retrieval
- Transaction history retrieval

---

##  Loan Management

- Loan application system
- Automated loan rule validation
- Admin approval workflow
- Loan disbursement
- Loan repayment tracking
- Loan status monitoring
- Repayment schedule generation
- Overdue/default loan detection

---

##  Async Processing (RabbitMQ)

RabbitMQ was implemented for background notification processing:

- Loan approval notifications
- Payment confirmation notifications
- Mock email/SMS dispatching

This ensures non-blocking API responses and cleaner system scalability.

---

##  Scheduled Jobs (Spring Scheduler)

Automated cron jobs were implemented to:

- Detect overdue loans
- Mark loans as defaulted
- Send repayment reminder notifications

---



#  Implemented Business Rules

## Loan Rules

- Loan amount cannot exceed 3× wallet balance
- Wallet must be funded before loan application
- Loan must be approved before disbursement
- Loan repayment updates wallet balance
- Overdue loans are automatically marked defaulted

## Wallet Rules

- Wallet balance can never go negative
- Every financial operation creates transaction logs
- Transactions are tracked using unique references

---

#  Authentication

The API uses JWT Bearer Authentication.

After login:

1. Copy returned JWT token
2. Click **Authorize** in Swagger
3. Paste token:

```text
Bearer YOUR_TOKEN
```

---

#  Seeded Test Data

Automatically seeds test users and wallets during application startup.

## 👨‍💼 Admin Account

```text
Email: admin@koins.com
Password: Admin@123
Role: ADMIN
```

### Admin Wallet

```text
Balance: ₦1,000,000
```

---

## Test User Account

```text
Email: user@koins.com
Password: User@123
Role: USER
```

### User Wallet

```text
Initial Balance: ₦50,000
Loan Disbursement: ₦20,000
Final Wallet Balance: ₦70,000
```

---

## Seeded Loan

A sample disbursed loan is automatically created for testing.

```text
Loan Amount: ₦20,000
Interest Rate: 5%
Duration: 30 Days
Repayment Amount: ₦21,000
Loan Status: DISBURSED
```

Loan Status Codes:

| Status | Meaning |
|---|---|
| 0 | Pending |
| 1 | Approved |
| 2 | Disbursed |
| 3 | Repaid |
| 4 | Defaulted |

---

# Environment Variables

Configure these in `application.properties` or Docker environment variables.

| Variable | Description |
|---|---|
| `SPRING_DATASOURCE_URL` | MySQL database URL |
| `SPRING_DATASOURCE_USERNAME` | MySQL username |
| `SPRING_DATASOURCE_PASSWORD` | MySQL password |
| `SPRING_RABBITMQ_HOST` | RabbitMQ hostname |
| `PAYSTACK_SECRET_KEY` | Paystack secret key |
| `PAYSTACK_CALLBACK_URL` | Paystack callback URL |

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/koins_db
spring.datasource.username=root
spring.datasource.password=root

spring.rabbitmq.host=localhost

paystack.secret.key=sk_test_xxxxxxxxx
paystack.callback.url=http://localhost:8080/api/v1/webhook/paystack
```

---

# Docker Support

The application is fully containerized using Docker and Docker Compose.

Services included:

- Spring Boot App
- MySQL Database
- RabbitMQ Broker

---

# Running Locally With Docker

## 1. Clone Repository

```bash
git clone <your-repository-url>
cd Koins-Backend
```

---

## 2. Build Project

```bash
mvn clean package -DskipTests
```

---

## 3. Start Containers

```bash
docker-compose up --build -d
```

---

## 4. Verify Running Containers

```bash
docker ps
```

---

## 5. Access Application

```text
http://localhost:8080
```

---



#  Performance & Reliability Highlights

##  Idempotent Payment Processing

Webhook verification prevents duplicate wallet crediting during retries.

---

##  Optimized UUID Storage

UUIDs are stored using `BINARY(16)` for:

- Faster indexing
- Reduced storage size
- Better query performance

---

##  Async Notification Architecture

RabbitMQ decouples notifications from core API processing.

This improves:

- Performance
- Scalability
- Reliability

---

## Transaction Safety

Critical financial operations use:

```java
@Transactional
```

to guarantee rollback and consistency.

---

#  Core API Endpoints

## Authentication APIs

```text
POST /api/v1/auth/signup
POST /api/v1/auth/login
POST /api/v1/auth/logout
POST /api/v1/auth/recover-password
POST /api/v1/auth/resend-otp
PUT  /api/v1/auth/profile
```

---

## Wallet APIs

```text
POST /api/v1/wallet/fund
GET  /api/v1/wallet/balance
GET  /api/v1/transactions/history
```

---

## Loan APIs

```text
POST /api/v1/loans/apply
PUT  /api/v1/loans/approve/{loanId}
PUT  /api/v1/loans/disburse/{loanId}
POST /api/v1/loans/repay/{loanId}
GET  /api/v1/loans/{loanId}
GET  /api/v1/loans/all
```

---

#  Bonus Features Implemented

 RabbitMQ Messaging  
 Scheduled Jobs  
 Docker Containerization  
 Swagger Documentation  
 Mock Email/SMS Notifications  
 Payment Gateway Integration  
 JWT Authentication  
 Unit Testing  
 Async Notification Processing  
 Loan Reminder System  

---
 License

This project was developed for the **Koins Backend Developer Assessment**.
