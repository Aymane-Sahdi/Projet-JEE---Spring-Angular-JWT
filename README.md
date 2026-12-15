# Digital Banking: Spring Boot + Angular + JWT

A small online banking application: customers, current and saving accounts, debits, credits and transfers, with a paged history of operations. The back end is a Spring Boot REST API secured with JWT; the front end is an Angular 19 single-page app.

## Features

- **Customers:** list, search by name, create, update and delete (deleting a customer removes their accounts).
- **Accounts:** current accounts with an overdraft limit, saving accounts with an interest rate.
- **Operations:** debit, credit and transfer between accounts, with balance checks (a saving account cannot go below zero, a current account cannot go past its overdraft).
- **History:** paged list of an account's operations, newest first.
- **Security:** login returns a signed JWT (HS512). `USER` can read; `ADMIN` can also create, delete and move money. The Angular app keeps the token, adds it to every API call, hides admin actions from other users and sends you back to the login page when the token expires.
- **API docs:** Swagger UI generated from the controllers.

## Tech stack

| Layer | Technologies |
|---|---|
| Back end | Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA, Spring Security (OAuth2 resource server, JWT), Bean Validation, springdoc-openapi |
| Database | H2 in memory by default, MySQL with the `mysql` profile |
| Front end | Angular 19 (standalone components, reactive forms, functional guards and HTTP interceptor), Bootstrap 5 |
| Tests | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test |

## Project structure

```
backend/    Spring Boot REST API (port 8085)
  entities/       Customer, BankAccount (CurrentAccount, SavingAccount), AccountOperation
  repositories/   Spring Data JPA repositories
  dtos/ mappers/  API objects and entity <-> DTO mapping
  services/       business rules (balance checks, transfers, paging)
  web/            REST controllers and error handling
  security/       JWT configuration and /auth endpoints
frontend/   Angular application (port 4200)
  login/ customers/ new-customer/ customer-accounts/ accounts/
  services/ guards/ interceptors/
```

## Running it

**Back end** (Java 21):

```bash
cd backend
./mvnw spring-boot:run      # or: mvn spring-boot:run
```

The API starts on http://localhost:8085 with demo data (4 customers, 2 accounts each). Swagger UI is at http://localhost:8085/swagger-ui.html and the H2 console at http://localhost:8085/h2-console (JDBC URL `jdbc:h2:mem:bank-db`).

**Front end** (Node 18+):

```bash
cd frontend
npm install
npx ng serve
```

Open http://localhost:4200 and sign in.

**Demo users** (for local use only):

| Username | Password | Role |
|---|---|---|
| `user1` | `12345` | USER (read only) |
| `admin` | `12345` | USER, ADMIN |

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `JWT_SECRET` | random key at each start | HS512 signing key, at least 64 characters. Set it to keep tokens valid across restarts. |
| `DEMO_PASSWORD` | `12345` | Password of the two demo users |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | local MySQL | Used with `--spring.profiles.active=mysql` |

## REST API

All endpoints except `/auth/login` need `Authorization: Bearer <token>`. Errors come back as `{"message": "..."}`.

| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/auth/login` | public | `{username, password}` → `{accessToken}` |
| GET | `/auth/profile` | USER | Current user and roles |
| GET | `/customers`, `/customers/search?keyword=` | USER | List or search customers |
| GET | `/customers/{id}`, `/customers/{id}/accounts` | USER | One customer, their accounts |
| POST, PUT, DELETE | `/customers`, `/customers/{id}` | ADMIN | Create, update, delete |
| GET | `/accounts`, `/accounts/{id}` | USER | Accounts |
| GET | `/accounts/{id}/pageOperations?page=&size=` | USER | Paged history with balance |
| POST | `/accounts/current`, `/accounts/saving` | ADMIN | Open an account |
| POST | `/accounts/debit`, `/accounts/credit` | ADMIN | `{accountId, amount, description}` |
| POST | `/accounts/transfer` | ADMIN | `{accountSource, accountDestination, amount, description}` |

## Tests

```bash
cd backend
mvn test
```

14 tests cover the banking rules (overdraft, saving account floor, transfers, paging, search) and the security rules (no token, wrong password, USER vs ADMIN, validation errors, 404 messages).
