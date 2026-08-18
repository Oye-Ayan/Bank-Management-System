# 🏦 Bank Management System (REST API)

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-brightgreen.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)
![Hibernate](https://img.shields.io/badge/Hibernate-ORM-lightgrey.svg)
![JWT](https://img.shields.io/badge/Security-JWT-yellow.svg)

A professional-grade, intermediate-level REST API for a Bank Management System built from scratch using **Java 21**, **Spring Boot 3**, and **MySQL**. This project demonstrates enterprise software engineering practices, including Clean Architecture, ACID transactions, stateless authentication, and comprehensive testing.

## 🚀 Key Features

### 1. Security First
* **Stateless Authentication:** Implemented custom JWT (JSON Web Tokens) filtering and validation to secure all private endpoints.
* **Role-Based Access Control:** Configured via Spring Security `SecurityFilterChain`.
* **Password Hashing:** Utilizing `BCryptPasswordEncoder` to protect user credentials.

### 2. Core Banking Logic
* **Account Management:** Users can register and automatically open Checking/Savings accounts with auto-generated 10-digit unique account numbers.
* **Financial Precision:** All monetary values strictly utilize `BigDecimal` with `DECIMAL(19,4)` database constraints to prevent floating-point arithmetic errors.
* **Concurrency Control:** Leveraged JPA `@Version` for **Optimistic Locking** to prevent concurrent overdrafts and race conditions during high-volume transactions.

### 3. ACID Transactions
* **Atomic Transfers:** The Transfer API utilizes Spring's `@Transactional` to guarantee that deducting funds from Account A and crediting Account B happen atomically. If either fails, the entire transaction rolls back.
* **Isolation Levels:** Enforced `Isolation.READ_COMMITTED` to prevent dirty reads across concurrent threads.

### 4. Robust Engineering
* **Global Exception Handling:** A centralized `@ControllerAdvice` catches custom exceptions (`ResourceNotFoundException`, `BadRequestException`) and validation errors (`MethodArgumentNotValidException`), returning a standardized JSON error format.
* **DTO Pattern:** Complete separation between Database Entities and API Responses to prevent over-posting and secure internal entity states.
* **Database Migrations:** Configured **Flyway** for automated, version-controlled database schema migrations.

---

## 🛠️ Tech Stack

* **Backend:** Java 21, Spring Boot 3.3.3 (Web, Data JPA, Security, Validation)
* **Database:** MySQL 8.0 (Production), H2 Database (In-Memory for Integration Tests)
* **Authentication:** JJWT 0.12.6
* **Documentation:** Springdoc OpenAPI (Swagger UI)
* **Testing:** JUnit 5, Mockito, Spring Boot Test, MockMvc
* **Build Tool:** Maven

---

## 🔌 API Endpoints

A fully interactive Swagger UI is available at `/swagger-ui/index.html` when running the application.

### Authentication
* `POST /api/v1/auth/register` - Register a new customer
* `POST /api/v1/auth/login` - Authenticate and receive a JWT

### Accounts
* `POST /api/v1/accounts` - Open a new account (Savings/Current)
* `GET /api/v1/accounts/me` - View my accounts
* `GET /api/v1/accounts/{accountNumber}` - View specific account details

### Transactions
* `POST /api/v1/accounts/{accountNumber}/transactions/deposit` - Deposit funds
* `POST /api/v1/accounts/{accountNumber}/transactions/withdraw` - Withdraw funds
* `POST /api/v1/accounts/{accountNumber}/transactions/transfer` - Transfer funds to another account
* `GET /api/v1/accounts/{accountNumber}/transactions` - Get complete transaction history

---

## 🧪 Testing Suite

This project includes both Unit and Integration tests to guarantee business logic integrity:

* **Unit Tests:** `AccountServiceTest` and `TransactionServiceTest` utilize **Mockito** to test core business logic (balance checks, exceptions) in isolation.
* **Integration Tests:** `AuthControllerTest` utilizes **MockMvc** alongside an in-memory **H2 Database** (configured via `application-test.yml`) to test the complete HTTP request lifecycle and database persistence without polluting the production database.

Run the test suite using:
```bash
mvn test
```

---

## 🏃‍♂️ How to Run Locally

1. **Prerequisites:** 
   * Java 21 installed.
   * MySQL 8.0 server running locally.

2. **Database Setup:**
   * Create a database named `bank_db` in MySQL.
   * The application uses `root` with password `0987` by default. Update `src/main/resources/application.yml` if your local MySQL credentials differ.

3. **Start the Application:**
   ```bash
   mvn spring-boot:run
   ```
   *Flyway will automatically create all necessary tables upon startup.*

4. **Access the API:**
   * Navigate to `http://localhost:8080/swagger-ui/index.html` to explore and test the endpoints!
