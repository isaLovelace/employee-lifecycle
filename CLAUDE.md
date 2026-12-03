# Employee Lifecycle

Portfolio backend that manages the lifecycle of an employee: registration, onboarding,
automatic account setup and activation, inactivation and reactivation, contract decisions
(renew or schedule termination) and termination. The goal is a coherent lifecycle with sound
rules, not a broad HR system. Do not add features outside the functional specification.

## Stack

- Backend: Java, Spring Boot, Spring Data JPA, Flyway, PostgreSQL 16, MapStruct, Lombok, springdoc.
  Target after the migration in progress: Spring Boot 4.1 and Java 25.
- Frontend: Angular 17. Built with AI assistance and reviewed by the author.
- Backend code lives in `backend/src/main/java/com/lovelace/backend/`, organised by feature:
  `employee`, `contract`, `provisioning` (account setup), `department`, `office`, `config`, `shared`.

## Commands

Run backend commands from `backend/`.

- Start the database: `docker compose up -d`
- Build and run all tests: `./mvnw clean verify`
- Run the application: `./mvnw spring-boot:run` (Swagger UI at http://localhost:8080/swagger-ui.html)
- Frontend, from `frontend/`: `npm install`, then `npm start` (proxies `/api` to port 8080)

## How work is divided

The author writes the domain logic herself; the agent supports and reviews it.

- Written by the author: business rules (status transitions, contract end date and decision
  window, account setup eligibility, work email), fixes for findings in the Technical Review,
  and the tests for those rules. For this work, review and point out problems, but do not
  write the implementation unless the author asks for it explicitly.
- Written by the agent and reviewed by the author: framework and dependency upgrades,
  build and CI configuration, boilerplate, tests for existing code when asked, and the
  frontend. Always present a plan first and keep each change small enough to review.
- Explain any non-obvious change. The author must be able to explain every line that is merged.

## Rules you must follow

- Never edit an existing Flyway migration. Add a new migration with the next version number.
- Never change the development database directly.
- An employee's status changes only through explicit lifecycle actions, which always write a
  status history entry. Never through the general edit request, and never through a setter
  called from outside the lifecycle code.
- Contract policies are immutable: never update or delete one. New terms mean a new policy.
- Never delete employees, contracts, status history or account setup requests. History is kept.
- Keep changes to what was asked. If something else looks wrong, say so instead of changing it.
- Do not add dependencies without asking first.

## Tests

A change is done only when its tests exist and pass.

- Unit tests for pure rules (end date, decision window, work email, allowed transitions).
- Integration tests on a real PostgreSQL with Testcontainers for queries, transactions,
  constraints and the scheduled jobs.
- MockMvc tests for request binding, validation and error responses.
- Do not write tests that only mock the repository and repeat the implementation.

## Commits

- One branch per task, small commits.
- Message format: `type(scope): message`, for example `fix(provisioning): only activate ONBOARDING employees (T-02)`.
  Types: feat, fix, test, refactor, chore, docs. Reference the T-xx or B-xx id when there is one.

## Where the decisions live

- Functional specification (use cases UC-xx, backlog B-xx) and Technical Review (findings T-xx,
  decisions TQ-xx) are kept in the author's Google Drive. Ask the author when a rule is unclear;
  do not guess business rules.

## Mistakes to avoid in this project

Add an entry here each time the agent makes a mistake worth not repeating.

- (none yet)
