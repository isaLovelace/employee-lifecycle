# Employee Lifecycle

[![Backend CI](https://github.com/isaLovelace/employee-lifecycle/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/isaLovelace/employee-lifecycle/actions/workflows/backend-ci.yml)

A Spring Boot backend that manages the lifecycle of an employee: registration, onboarding, automatic account setup and activation, inactivation and reactivation, contract decisions (renew or schedule termination) and termination.

The goal is a **coherent lifecycle with sound rules**, not a broad HR system. The project follows **spec-driven development**: the behaviour is defined in a [functional specification](docs/functional-specification.md), the code is reviewed against it in a [technical review](docs/technical-review.md), and the work is built from those documents area by area.

> **Status: work in progress.** The foundation (search, registration, automatic account setup, persistence, CI) is in place. The lifecycle actions are being built area by area. The sections below separate what works today from what is decided but not built yet.

## The lifecycle

```mermaid
stateDiagram-v2
    direction LR
    [*] --> ONBOARDING : register
    ONBOARDING --> ACTIVE : account set up
    ACTIVE --> INACTIVE : inactivate
    INACTIVE --> ACTIVE : reactivate
    ONBOARDING --> TERMINATED : cancel onboarding
    ACTIVE --> TERMINATED : terminate
    INACTIVE --> TERMINATED : terminate
    TERMINATED --> [*]

    classDef onboarding fill:#fff4d6,stroke:#d99a00,stroke-width:2px,color:#5c4200
    classDef active fill:#dcf5e3,stroke:#2e9e5b,stroke-width:2px,color:#14532d
    classDef inactive fill:#e8ecf2,stroke:#6b7a90,stroke-width:2px,color:#2d3748
    classDef terminated fill:#fde2e1,stroke:#c94a44,stroke-width:2px,color:#7f1d1d

    class ONBOARDING onboarding
    class ACTIVE active
    class INACTIVE inactive
    class TERMINATED terminated
```

These are the status transitions decided in [TQ-02](docs/technical-review.md#6-technical-decisions). When a contract ends without a renewal, the daily contract end job will also move the employee to `TERMINATED`. `TERMINATED` is final, nothing returns to `ONBOARDING`, and every change writes a status history entry. Today, registration and automatic activation follow these rules; the other actions are being built, and the general edit and the delete endpoint still bypass them (see Known issues). Details: [functional specification, section 3](docs/functional-specification.md#3-domain-reference).

## What works today

**Backend (REST API, `/api/v1`)**

- **Search employees** (`GET /employees`): optional filters by status, office and department. Values within a filter are combined with OR, different filters with AND. No match returns an empty list. Blank values and unknown parameter names return 400.
- **Register an employee** (`POST /employees`): in one transaction, creates the employee in `ONBOARDING`, records the first status history entry (`HIRED`), creates the current contract from the chosen contract policy (end date calculated from the start date and the policy) and registers an account setup request.
- **Automatic account setup**: a scheduled job (every 5 minutes by default) picks up pending requests whose contract has started, generates a unique company email (first letter of the first name plus the last name, with a number added when taken), sets the employee to `ACTIVE` and records the status history entry. A request gets up to 3 attempts; after that it is marked `FAILED`.
- **Employee details** (`GET /employees/{id}`): personal data, company data and the current contract.
- **Reference data**: departments, offices and contract policies (`GET /departments`, `/offices`, `/contract-policies`), seeded by Flyway.
- A shared error response with error codes for validation errors, unknown resources and unknown query parameters, and OpenAPI documentation with Swagger UI.

**Frontend (Angular 17, early version)**

- Employee list with the three filters. The details page and the registration form are not built yet (see Known issues).
- The frontend will be rebuilt with AI assistance once the backend areas are in place. The backend is the focus of this project.

## Known issues

These are documented in the [technical review](docs/technical-review.md) and are fixed as part of the area they belong to:

- The general edit (`PATCH /employees/{id}`) still accepts a status and saves it without a transition rule or a history entry (T-01). By design, status will change only through lifecycle actions.
- Termination is still a `DELETE` endpoint that only sets the status to `TERMINATED` (T-05). It will be replaced by a terminate action with a reason, a history entry and contract closure.
- Account setup does not yet check that the employee is still in onboarding (T-02), and its failure handling has two known defects (T-03, T-04).
- The "current contract" lookup does not filter by the current flag, which will matter once an employee has more than one contract (T-06).
- The work email rule fails for a name with no letters from a to z after removing accents, drops letters such as ø or ł, and skips the plain address when a similar one exists (T-09). The fix is transliteration with a fallback to the employee id (B-22).
- Error responses have two defects: a stack trace in the body of some 404s (T-45), and a 500 instead of the real status when the request accepts only HTML, as a browser does (T-46). Use `Accept: application/json` or Swagger UI to see the real error.
- The frontend details page is a placeholder, and the Add Employee button does nothing yet (T-36).
- The frontend tests are out of date (7 of 9 fail) and will be rewritten with the frontend in phase 2 (T-37).

## Design decisions

Decided, and being implemented area by area:

- **Status changes only through explicit lifecycle actions**, each writing a status history entry. One pure policy class holds all transition rules, and one lifecycle service is the only place that changes status ([TQ-02](docs/technical-review.md#6-technical-decisions)).
- **One endpoint per lifecycle action** (`POST /employees/{id}/terminate`, `/inactivate`, `/reactivate`, …), returning 409 when a rule rejects the action ([TQ-03](docs/technical-review.md#6-technical-decisions)).
- **Contract policies are immutable**: new terms mean a new policy, so past contracts never change ([TQ-07](docs/technical-review.md#6-technical-decisions)).
- **The termination reason lives only in the status history**, so each fact is stored in one place ([T-15](docs/technical-review.md#52-database-schema-and-migrations)).
- **History is kept**: employees, contracts, status history and account setup requests are never deleted.

## Tech stack

- **Backend:** Java 25, Spring Boot 4.1, Spring Data JPA (Specifications for search), Flyway, PostgreSQL 16, MapStruct, Lombok, springdoc-openapi
- **Tests:** JUnit, AssertJ, MockMvc, Testcontainers (PostgreSQL)
- **CI:** GitHub Actions
- **Frontend:** Angular 17

The backend is organised by feature: `employee`, `contract`, `provisioning` (account setup), `department`, `office`, plus `config` and `shared`.

## Getting started

**Prerequisites:** Java 25, Docker (also needed by the tests), and Node.js 18.13+ or 20.9+ for the frontend.

Run the backend commands from `backend/`:

```bash
# 1. Start PostgreSQL from backend/docker-compose.yml (bound to localhost only)
docker compose up -d

# 2. Build and run all tests (needs Docker running: the integration tests start their own PostgreSQL container)
./mvnw clean verify

# 3. Run the application (needs the database from step 1)
./mvnw spring-boot:run
```

- API: http://localhost:8080/api/v1/offices (all endpoints are under `/api/v1`)
- Swagger UI: http://localhost:8080/swagger-ui.html

The database settings can be overridden with the environment variables `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`. The defaults match `docker-compose.yml` and are meant for local development only.

SQL logging is off by default. To see the SQL and its parameters, pass the log levels as program arguments, for example:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--logging.level.org.hibernate.SQL=DEBUG --logging.level.org.hibernate.orm.jdbc.bind=TRACE"
```

Example search:

```bash
curl "http://localhost:8080/api/v1/employees?statuses=ACTIVE,ONBOARDING&officeIds=1"
```

The database starts without employees. Example registration (department 1, office 1 and contract policy 4, the permanent contract, come from the seed data):

```bash
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d "{\"firstName\":\"Ada\",\"lastName\":\"Lovelace\",\"phone\":\"912345678\",\"address\":\"1 Main St, Lisbon\",
       \"departmentId\":1,\"officeId\":1,\"contractPolicyId\":4,\"contractStartDate\":\"$(date +%F)\"}"
```

The employee is created as `ONBOARDING`. At the next run of the account setup job (every 5 minutes) it gets its company email and becomes `ACTIVE`, as long as the contract start date is today or earlier (the example uses today's date). Use the returned id with `GET /api/v1/employees/{id}`.

Frontend, from `frontend/` (proxies `/api` to port 8080):

```bash
npm install
npm start
```

Then open http://localhost:4200.

## Tests and CI

The test strategy is part of the specification ([section 9](docs/functional-specification.md#9-test-strategy-and-continuous-integration)):

- **Unit tests** for pure rules.
- **MockMvc tests** for request binding, validation and error responses (the search endpoint is covered in detail).
- **Integration tests on a real PostgreSQL** with Testcontainers, for queries, transactions and constraints.
- **End-to-end tests through the user interface** (Playwright), for a small set of lifecycle journeys such as register → automatic activation → terminate. Planned for phase 3, once the rebuilt frontend is stable.
- No tests that only mock the repository and repeat the implementation.

Today the suite covers the search endpoint and the application start-up against PostgreSQL with all migrations applied. One older search service test still mocks the repository; it will be replaced by PostgreSQL integration tests (T-33). Every new area comes with its tests.

GitHub Actions runs `./mvnw clean verify`, including the Testcontainers tests, on every push to `main` and on every pull request. The frontend is not in the pipeline yet.

## How this project was built

- **Spec-driven development.** The use cases, rules and open questions were written and closed in the [functional specification](docs/functional-specification.md) before the remaining features were built, and every change, including AI-assisted work, is checked against it. A [technical review](docs/technical-review.md) records every finding (T-xx) and technical decision (TQ-xx), with a status and a change log.
- **Area by area.** Each area starts from its use case and its findings. A defect is either fixed with a test or disappears with the new design, and the area is built in small pull requests with tests.
- **AI-assisted.** I write the business rules, their fixes and their tests. [Claude Code](https://claude.com/claude-code) helps with framework upgrades, build and CI configuration, boilerplate and reviews, and will help rebuild the frontend. I review everything it produces, and its contributions are visible as co-authors in the commit history.
- **Conventions.** See [Conventions](#conventions) below.

## Roadmap

Three phases: first a clean, finished backend (the MVP), then the frontend, then end-to-end tests.

**Phase 1: backend MVP**, area by area, in this order (subject to change):

1. **Search:** finish the PostgreSQL integration tests (T-33) and small API clean-ups (T-24).
2. **Lifecycle core:** the transition policy, the lifecycle service and an edit request without status (TQ-02, T-01).
3. **Account setup:** eligibility and failure handling fixes, the work email rule and manual retry (UC-05, UC-06).
4. **Inactivate and reactivate** (UC-08).
5. **Terminate employment** with a reason, replacing `DELETE` (UC-09).
6. **Contracts:** immutable contract policies, the end date rule and its preview at registration, the decision window, renewal, scheduled termination and the daily contract end job (UC-02, UC-10 to UC-12).

Each area also adds what the details and search responses need for it: status history, account setup state and decision window (B-10, B-12, B-24).

**Phase 2: frontend.** The screens are rebuilt with AI assistance: registration form, employee details with the lifecycle actions, alerts on the list.

**Phase 3: end-to-end tests** through the user interface (Playwright), for the main lifecycle journeys.

Later: pagination, leave management, deployment, mutation testing (T-44) and more. See [Future improvements](docs/functional-specification.md#8-future-improvements).

## Known limitations

- **No authentication.** Changes made through the API are recorded with the actor `USER`, and changes made by the scheduled job with `SYSTEM`.
- **Account setup only assigns a company email.** No real mailbox or login is created.
- **The scheduled job assumes a single running instance** (T-12).
- **Account setup that keeps failing until the contract ends** is not prevented. The planned contract end job will terminate such an employee at the end date and cancel the request (UC-05, UC-11); prevention is designed only if real failures show it is needed.
- **Pagination and ordering** of search results are not planned yet (future improvement).

## Conventions

- **Branches:** one per task, named `type/short-description`, lowercase with hyphens and the finding or backlog id, for example `test/t-33-search-integration`.
- **Commits:** [Conventional Commits](https://www.conventionalcommits.org/), `type(scope): message`, with the T-xx or B-xx id when there is one, for example `fix(provisioning): only activate ONBOARDING employees (T-02)`. Types: `feat`, `fix`, `test`, `refactor`, `chore`, `docs`, `style`, `ci`.
- **Pull requests:** every change goes through a pull request with the [template](.github/pull_request_template.md) and is merged only when CI is green.
- **Reviews:** comments follow [Conventional Comments](https://conventionalcomments.org/) (`suggestion:`, `issue:`, `question:`, …).
- **Database:** an existing Flyway migration is never edited; every change is a new migration.

## Documentation

- [Functional specification](docs/functional-specification.md): use cases, rules, backlog, the three phases, test strategy and future improvements.
- [Technical review](docs/technical-review.md): findings, technical decisions and their status.

## Author

Cátia ([@isaLovelace](https://github.com/isaLovelace))
