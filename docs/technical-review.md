# Employee Lifecycle – Technical Review

**Status:** Started on 14 November 2026 (code baseline: commit 57e15a9) and kept up to date since then: the Status column of each finding shows what is done, and the change log in section 8 records every update. **Last updated:** 12 December 2026.

> This is a living document, updated as the work progresses. The functional rules are in the [Functional Specification](functional-specification.md).

## 1\. Summary

This document is the technical record of the backend: its design foundations, the findings (T-xx) with their status, and the technical decisions (TQ-xx). The functional rules are in the [Functional Specification](functional-specification.md).

Decisions: Spring Boot 4.1 and Java 25 (TQ-01, done), where the status rules live (TQ-02), the shape of the lifecycle endpoints (TQ-03), the database name (TQ-06, done) and immutable contract policies (TQ-07). Still open: the error response format (TQ-04) and the acting user (TQ-05).

Main open defects and risks, each fixed as part of its area:

* The general edit can set any status, with no rule and no history (T-01).
* Account setup can activate an employee who is no longer in onboarding (T-02).
* A failed account setup can be saved as completed, leaving the employee stuck (T-03, T-04).
* Termination only changes the status (T-05).
* The current contract query does not filter by current, which breaks once an employee has a second contract (T-06).

## 2\. Scope

* Covers the backend: source code, database migrations, tests, build and configuration. The frontend is covered briefly, since it will be rebuilt in phase 2.
* Each defect is fixed together with a test that fails before the fix and passes after it; the other findings are closed by building the behaviour defined in the functional specification, or checked by the build and CI. The backend build and tests run in continuous integration on every push to main and every pull request.

## 3\. How to read the findings

* **Type.** Defect: the code does the wrong thing today. Risk: it works today and breaks when a planned feature arrives. Improvement: quality, clarity or missing support.  
* **MVP.** Must: needed for a trustworthy MVP. Should: worth doing in the MVP if time allows. Later: a known limitation or future improvement. Frontend findings (section 5.7) are prioritised for phase 2.  
* **Related.** Use cases (UC), backlog items (B) and questions (Q) from the functional specification, and technical decisions (TQ) from section 6\.

## 4\. Design foundations

* Flyway migrations are incremental and carry real constraints: status and reason checks, foreign keys, and a partial unique index that allows only one current contract per employee.  
* Hibernate validates the schema instead of generating it.  
* Code is organised by feature (employee, contract, provisioning, department, office), with request and response types per use case.  
* Account setup is split into an orchestrator, a transactional processor and a failure handler.  
* Timestamps are stored in UTC and audit fields are filled automatically.  
* Errors handled by the application share one response shape with error codes (T-20 covers the remaining cases).  
* The API is described with OpenAPI, so its contract can be read and tried in Swagger UI.

## 5\. Findings

### 5.1 Lifecycle and domain rules

| ID | Finding | Type | MVP | Related | Status |
| :---- | :---- | :---- | :---- | :---- | :---- |
| T-01 | The edit request has a status field and the service saves it directly. Any status can be set, with no transition rule and no history entry. | Defect | Must | UC-04, B-17 | Open |
| T-02 | The account setup query selects by request status, retry count and contract start date only. It does not check that the employee is in onboarding or that the contract has not ended, and nothing is rechecked inside the processing transaction. | Defect | Must | UC-05, B-07, Q-11 | Open |
| T-03 | When account setup fails at commit, the database rolls back but the request object in memory is already marked completed. The failure handler saves that object, so the request ends as completed with an error message, the employee stays in onboarding and nothing retries. | Defect | Must | UC-05 | Open |
| T-04 | The failure handler saves the full exception message into a 1000-character column and is not protected itself. A long message makes it fail, which stops the rest of the batch and leaves the retry count unchanged. | Risk | Must | UC-05 | Open |
| T-05 | The delete endpoint sets the status to terminated and nothing else: no reason, no history entry, no contract closure. It works from any status, including terminated. | Defect | Must | UC-09, B-21 | Open |
| T-06 | The repository method findCurrentByEmployeeId does not filter by current. Spring Data ignores the word between "find" and "By", so the query is "find by employee id". It works only while each employee has one contract and fails with an error as soon as a renewal adds a second one. | Risk | Must | UC-03, UC-12, B-14 | Open |
| T-07 | Employee details answer "not found" when the employee has no current contract. That will happen for terminated employees once termination closes the contract. | Risk | Must | UC-03, UC-09 | Open |
| T-08 | Status can be changed from anywhere, because the entities expose public setters, and the transition rules are spread across the code. Their single home is decided in TQ-02 (one lifecycle policy, one lifecycle service); this finding closes when that is built. | Improvement | Must | TQ-02 | Open |
| T-09 | The work email rule fails for names with no letters from a to z, drops letters such as ø or ł, and skips the plain address when a different address starts the same way. Decided 20 Nov (Q-15): transliterate with the ICU4J library before building the address, fall back to the employee id when no letter remains, and fix the prefix lookup. Planned unit tests per script: Latin with accents, ø and ł, Cyrillic, Greek, Chinese, and a name that falls back to the id. | Defect | Must | UC-05, B-22, Q-15 | Open |
| T-10 | The code reads the current date and time directly. Jobs and date rules cannot be tested without a clock that tests control, and jobs cannot be triggered on demand. | Improvement | Must | Section 9 of the specification | Open |
| T-11 | The maximum number of retries is hardcoded in two classes and the email domain in one. The job interval is already a property. | Improvement | Should | UC-05 | Open |
| T-12 | The scheduled job assumes a single running instance. Two instances would process the same request twice. | Risk | Later | Known limitation | Open |
| T-38 | The end date calculation sits inside the contract entity. Registration and the new preview endpoint must share one calculation. The rule changes to start date plus duration minus one day, and start dates on the 29th to the 31st need a decided result and tests. | Improvement | Must | UC-02, B-09, B-11 | Open |

### 5.2 Database schema and migrations

| ID | Finding | Type | MVP | Related | Status |
| :---- | :---- | :---- | :---- | :---- | :---- |
| T-13 | The contract policy seed is a repeatable migration with a plain insert, and the table has no unique constraint. Any change to the seed file inserts the four policies again. | Risk | Must | Q-17 | Open |
| T-14 | Contract policies have no active flag, so an old policy cannot be retired without being changed. Planned fix: an active flag, with the registration lookup returning active policies only (TQ-07). Immutability itself is T-39; the insert-only seed is T-13. | Improvement | Must | Q-17 | Open |
| T-15 | The contract table cannot yet record how a contract ended: there is no column for an early closure or for a contract closed before it started (an ONBOARDING employee terminated before the start date), no check that the end date is after the start date, and scheduled termination is only a flag. The missing columns are added in one migration, before UC-09, UC-10 and UC-12 are built. Planned design, to be confirmed when the contracts area is built: closed_on (date) and closure_type (SUPERSEDED, EXPIRED, TERMINATED, NOT_STARTED). SUPERSEDED means the next contract took over; the screen shows “Renewed” when both contracts share the same policy, so a future policy change on renewal (such as “Converted to Permanent”) needs no model change. A closed contract is never current, enforced by a database constraint (current = true implies closed_on IS NULL); because of the unique index on current, the old contract stops being current before the new one becomes current. A contract terminated before its start date gets closed_on equal to its start_date and closure_type NOT_STARTED (decided 17 Nov), so the date check needs no exception. The termination reason stays only in the status history, so each fact lives in one place. A renewal closes a contract without a status change, which is why the contract has its own closure type. | Improvement | Must | B-14, B-15, B-16, B-21 | Open |
| T-16 | New values need new migrations, because statuses and reason codes are enforced by check constraints: a CANCELLED account setup status (decided 17 Nov, Q-06) and the new dismissal reason code. | Improvement | Must | Q-06, Q-16 | Open |
| T-17 | Open session in view is left at its default (enabled), so entities can be lazily loaded outside a transaction, in the web layer, where the extra queries go unnoticed. Planned fix: spring.jpa.open-in-view=false, so that lazy loading outside a transaction fails early. | Improvement | Should |  | Open |
| T-18 | Column sizes differ from the validation rules: phone 30 against 20, address 255 against 100, names 255 against 100\. Harmless; to be aligned with the validation (T-23). | Improvement | Later |  | Open |
| T-19 | The database is still named employee\_management\_system. | Improvement | Should | TQ-06 | Done 10 Dec 2026 (PR \#3) |
| T-39 | ContractPolicy is a plain mutable entity with setters, so a saved policy could still change. Planned fix: @Immutable (Hibernate) and no setters, so that a saved policy can never change. This is what makes it safe for contracts to keep reading their terms from the policy. | Improvement | Must | Q-17, B-23, TQ-07 | Open |

### 5.3 API and error handling

| ID | Finding | Type | MVP | Related | Status |
| :---- | :---- | :---- | :---- | :---- | :---- |
| T-20 | Error handling covers validation, malformed JSON, not found and unknown query parameters. Everything else falls back to Spring's default response, which has a different shape: unexpected errors, a non-numeric id in the path, unsupported methods and database conflicts. | Improvement | Must | TQ-04 | Open |
| T-21 | There is no error for a rule violation, such as a forbidden status transition. The lifecycle actions need one, with its own error codes. | Improvement | Must | UC-06 to UC-12 | Open |
| T-22 | The lifecycle actions have no endpoints yet, and termination still uses the delete endpoint. Their shape is decided in TQ-03: one POST endpoint per action, the same for all of them, with DELETE removed. | Improvement | Must | TQ-03 | Open |
| T-23 | The edit request validates less than registration: no name pattern, no sizes, nothing on phone. | Improvement | Should | UC-04, B-17 | Open |
| T-24 | Small contract inconsistencies: edit returns the search row type, delete returns 200 with no body, the details endpoint has no OpenAPI description, and the API is still titled "Employee Management API". | Improvement | Should |  | Open |
| T-25 | The error codes INVALID\_REQUEST and BAD\_REQUEST overlap in meaning. | Improvement | Later |  | Open |
| T-26 | There is no authentication. The acting user is hardcoded as "USER", so the history cannot say who made a change. | Risk | Later | TQ-05, known limitation | Open |
| T-41 | Swagger UI cannot call the employee search: it sends the list filters as one JSON string (statuses=\["ACTIVE",...\]) and gets 400\. The API itself works (curl with statuses=ACTIVE\&statuses=INACTIVE returns 200). Cause: springdoc documents the @ModelAttribute EmployeeFilterRequest argument as a single object parameter instead of one query parameter per field. Fixed with @ParameterObject on the argument, which only changes the documentation and only for this endpoint (rather than the global springdoc.default-flat-param-object setting). Found on 4 Dec 2026 while checking the Spring Boot 4.1 migration. | Defect | Must | UC-01 | Done 4 Dec 2026 (commit b957253) |
| T-43 | Idea (8 Dec 2026), not decided, to be reviewed with the lifecycle endpoints and the employee details page. The details response includes allowedActions, a list computed by EmployeeLifecyclePolicy (for example \["INACTIVATE", "TERMINATE"\]). The frontend shows only those buttons and never repeats the rules, which meets the frontend condition "no actions the status does not allow". The same policy builds the list and accepts or rejects each action, so the two cannot disagree; the 409 still protects the API if a client calls an action that is not listed. | Improvement | Should | TQ-02, TQ-03, T-22, T-36 | Open (idea) |
| T-45 | An error response for a path with no endpoint (for example GET /api/v1, 404) includes the Java stack trace in a trace field. Nothing in the application properties turns this on, and the cause is not found yet. No error response should expose a stack trace. | Risk | Should | T-20, TQ-04 | Open |
| T-46 | When the request accepts only HTML, as a browser does, an application error cannot be written as JSON and the response is a 500 Whitelabel page instead of the real status. Example: GET /api/v1/employees/999 opened in a browser returns 500; with Accept: application/json it returns the expected 404 EMPLOYEE\_NOT\_FOUND. | Defect | Should | T-20, TQ-04 | Open |

### 5.4 Configuration, build and delivery

| ID | Finding | Type | MVP | Related | Status |
| :---- | :---- | :---- | :---- | :---- | :---- |
| T-27 | Spring Boot 3.4.4 is out of open source support, and the build declares Java 17 while development is meant to use 21\. | Risk | Must | TQ-01 | Done 4 Dec 2026 (migration) |
| T-28 | There is no continuous integration workflow. | Improvement | Must | Section 9 of the specification | Done 8 Dec 2026 (PR \#2) |
| T-29 | The committed application properties hold the database credentials and debug SQL logging. The example file is out of date and contradicts the real one: it sets schema generation to "update" while the project uses Flyway with validation. The logging category org.hibernate.type.descriptor.sql has had no effect since Hibernate 6 (bind parameters are now logged under org.hibernate.orm.jdbc.bind). Kept out of the framework migration on purpose and fixed separately in PR #1. | Improvement | Should |  | Done 7 Dec 2026 (PR \#1) |
| T-30 | The build has no Testcontainers and no coverage report. MapStruct and springdoc are pinned to older versions. | Improvement | Must | Section 9 of the specification | Partly done: Testcontainers and versions done in the migration; coverage report open |
| T-31 | There is no way to start the whole application with one command. Docker Compose starts only the database, from inside the backend folder. | Improvement | Should | README | Open |
| T-42 | The development database in backend/docker-compose.yml is published as "5432:5432", which binds it on all network interfaces, not only on the developer's machine. On a shared network (for example public Wi-Fi), other devices can reach it with the committed development credentials; on Linux, ports published by Docker also bypass the ufw firewall. Fixed by binding it to localhost ("127.0.0.1:5432:5432"); the application and database tools connect through localhost and keep working. The user and password are also read from the same environment variables the application uses (DB\_USERNAME, DB\_PASSWORD), with local development defaults (for example \${DB\_PASSWORD:-postgres}), so no credential is hardcoded and nothing has to be set up after cloning. The database name stays fixed: it is not a secret, and a separate DB\_NAME variable could drift from the name inside the application's DB\_URL. A git-ignored .env with a committed .env.example was considered and rejected: the example would hold the same development password and add a setup step (see T-29). Found on 5 Dec 2026 while reviewing T-29. | Improvement | Should | T-29, T-31 | Done 7 Dec 2026 (PR \#1) |

### 5.5 Tests

| ID | Finding | Type | MVP | Related | Status |
| :---- | :---- | :---- | :---- | :---- | :---- |
| T-32 | There are four test classes: three about search and one that starts the application against PostgreSQL. Nothing tests registration, account setup, the email rule, contracts or status changes. | Improvement | Must | Section 9 of the specification | Open |
| T-33 | The search service test mocks the repository and checks that no predicate is added. It is the kind of test the project decided to avoid. A PostgreSQL test of the OR and AND behaviour would replace it. | Improvement | Should | UC-01 | Open |
| T-44 | Idea (11 Dec 2026), not decided: add mutation testing with PIT (pitest, a Maven plugin) to measure whether the tests catch real bugs, not only how much code they run. PIT makes small changes to the compiled main code (for example flips a condition or removes a filter) and reports every change that no test detects. It would run in CI as a separate, non-blocking job (scheduled or on demand), with the HTML report uploaded as an artifact; a minimum mutation score could be added later. Starting point: unit tests (for example the lifecycle policy from TQ-02), because integration tests make it slow. After the MVP. | Improvement | Later | T-30, T-28, TQ-02 | Open (idea) |

### 5.6 Documentation

| ID | Finding | Type | MVP | Related | Status |
| :---- | :---- | :---- | :---- | :---- | :---- |
| T-34 | There was no root README. Fixed with a README covering the project, its status, how to run it, tests and CI, how it is built, the roadmap and known limitations; the functional specification and this document are published in docs/. | Improvement | Must |  | Done 12 Dec 2026 |
| T-35 | Javadoc is uneven and partly out of date: some comments name types that no longer exist, and a leftover note sits in the account setup repository. Planned fix: Javadoc only for public service methods and non-obvious rules; the rest is removed. | Improvement | Should |  | Open |
| T-40 | The README had no place for design decisions. Fixed with a Design decisions section in the README, one line per decision, linked to its rationale where one is recorded: status changes only through lifecycle actions (TQ-02), one endpoint per action (TQ-03), immutable contract policies (TQ-07), the termination reason only in the status history, and history is kept. The contract closure type joins it once decided (T-15). | Improvement | Must | T-34, TQ-07 | Done 12 Dec 2026 |

### 5.7 Frontend

| ID | Finding | Type | MVP | Related | Status |
| :---- | :---- | :---- | :---- | :---- | :---- |
| T-36 | Only the list and its filters work. The Add Employee button does nothing, the details page is a placeholder, and the employee model does not match the search response. | Improvement | Must | B-01 to B-05 | Open |
| T-37 | At the last run, 7 of 9 frontend tests failed. The frontend is not in the pipeline yet; its tests are redone with the frontend in phase 2. | Defect | Must | T-28 | Open |

## 6\. Technical decisions

| ID | Decision | Options and preferred option | Status |
| :---- | :---- | :---- | :---- |
| TQ-01 | Spring Boot and Java versions | Options: stay on Spring Boot 3.4 (out of support) or move to Spring Boot 4.1 (supported, allows Java 25). | Decided 14 Nov 2026: Spring Boot 4.1 and Java 25. Done in the migration on 4 Dec 2026 (T-27). |
| TQ-02 | Where status transition rules live | Decided 8 Dec 2026: one pure EmployeeLifecyclePolicy class holds all transition rules, with one check per action (activate after account setup, inactivate, reactivate, terminate, renew, schedule termination) covering the current status and the business conditions. The service loads the data and passes it in, so the policy is unit-tested with plain objects. EmployeeLifecycleService is its only caller and the only place that changes status: it asks the policy, changes the status, writes the history entry and runs the side effects in one transaction. No public status setter; the status changes through one named entity method used only by the lifecycle service (exact mechanism settled in T-01; an ArchUnit rule could enforce it later). Request validation stays on the request DTOs (400); a rule violation returns 409\. The policy can also list the allowed actions for the frontend. Status rule per action: activate from ONBOARDING; inactivate from ACTIVE; reactivate from INACTIVE; terminate from ONBOARDING, ACTIVE or INACTIVE; TERMINATED is final; nothing returns to ONBOARDING; no change to the same status. Rehire of a former employee would be a new employment, not a change from TERMINATED (out of MVP). | Decided 8 Dec 2026 |
| TQ-03 | Shape of the lifecycle endpoints | Decided 8 Dec 2026: one POST endpoint per action under the employee: POST /api/v1/employees/{id}/terminate (reason, notes; also used for Cancel onboarding while ONBOARDING), /inactivate, /reactivate, /account-setup/retry, /contract/renew, /contract/schedule-termination. Each calls one method of EmployeeLifecycleService. Responses: 200 with the updated employee; 400 for invalid input; 409 with an error code (for example INVALID\_STATUS\_TRANSITION) when the policy rejects the action; 404 when the employee does not exist. The DELETE endpoint is removed (employees are never deleted). Each endpoint matches one button in the frontend. Rejected: a generic PATCH /{id}/status (hides intent, cannot express contract actions, reopens T-01) and a single /actions endpoint with a type field (one body for all actions, messy validation and documentation). | Decided 8 Dec 2026 |
| TQ-04 | Error response format | Options: complete the current error response, or adopt the standard problem details format that Spring supports. Preferred: complete the current one, since it works and the frontend will be written against it. | Open |
| TQ-05 | Who is the acting user | Authentication is outside the MVP; changes are recorded with the actor USER or SYSTEM. Preferred: keep it as a known limitation, stated in the README. | Open |
| TQ-06 | Rename the database after the project rename | Decided 8 Dec 2026: database employee\_lifecycle, container employee-lifecycle-postgres. Done in T-19 (PR #3). | Decided 8 Dec 2026 |
| TQ-07 | Contract policy immutability | Decided 17 Nov 2026\. A contract policy is never edited or deleted once it exists; to change terms, a new policy is created and the old one deactivated (active flag), and registration offers active policies only. Why: contracts read their type and duration from their policy, so a changed policy would silently rewrite the terms of past contracts. Alternative considered: copy the terms into each contract. Rejected because, with an immutable policy, the copy only duplicates data. Enforced by: @Immutable entity without setters (T-39), no update or delete endpoint, the foreign key from contracts, and an insert-only seed (T-13). | Decided 17 Nov 2026 |

## 7\. Roadmap

The work goes area by area. For each use case area, its findings are either fixed with a test or closed by building the behaviour defined in the functional specification, in small pull requests. The current order of the areas is in the [README roadmap](../README.md#roadmap).

## 8\. Change log

| Date | Change |
| :---- | :---- |
| 14 Nov 2026 | First review of the backend, schema, tests and configuration: findings T-01 to T-38, decisions TQ-01 to TQ-06. TQ-01 decided: Spring Boot 4.1 and Java 25. |
| 17 Nov 2026 | Contract closure model drafted (T-15). TQ-07 decided: immutable contract policies. New findings T-39 and T-40. |
| 4 Dec 2026 | Migration to Spring Boot 4.1 and Java 25 (T-27 done, T-30 partly done). New finding T-41, fixed (b957253). |
| 5 Dec 2026 | New finding T-42. |
| 7 Dec 2026 | T-29 and T-42 done (PR #1). Status column added to the findings. |
| 8 Dec 2026 | TQ-02, TQ-03 and TQ-06 decided. T-28 done: continuous integration (PR #2). New idea T-43. |
| 10 Dec 2026 | T-19 done (PR #3). |
| 11 Dec 2026 | New idea T-44. |
| 12 Dec 2026 | T-34 and T-40 done (README). Document updated for publication. New findings T-45 and T-46 (found while checking the README steps). |
