# Employee Lifecycle – Functional Specification

**Status:** Functional baseline closed on 20 November 2026. **Last updated:** 12 December 2026. **Code baseline:** the code on main as of 12 December 2026.

> This is a living document, updated as the work progresses. It defines the intended behaviour: where it differs from the code, the code is not finished yet. Technical findings and decisions are in the [Technical Review](technical-review.md).

## Scope at a glance

The work has three phases. Phase 1, the MVP, is a clean, finished backend: every backend rule in this document. Phase 2 rebuilds the frontend screens described here, with AI assistance. Phase 3 adds end-to-end tests through the user interface. Section 8 lists the future improvements outside the three phases. This table is the short version.

| Area | In scope (phases 1 to 3) | Out of scope (future) |
| :---- | :---- | :---- |
| Search | Filter by status, office and department. Contract decision alert on the list. | Pagination and ordering. |
| Registration | Three-tab form. End date calculated by the backend and previewed before saving. |  |
| Account setup | Automatic work email and activation once the contract starts. Manual retry after a failure. | Detailed attempt history. Creating a real mailbox or login. |
| Employee data | Details in three tabs (Personal info, Employment info, Contract info), with the status history and the contract history. Edit personal data, department and office; status and contract change only through the lifecycle actions. |  |
| Status changes | Inactivate and reactivate with a reason. Immediate termination with a reason, shown as Cancel onboarding before the employee is active. | Leave and absence management. |
| Contracts | Decision window before the end date. Renewal with the same policy. Scheduled termination at contract end. Automatic expiry when nobody decides. Contract history. | Changing the policy on renewal. Undoing a decision. Managing policies in the application. |
| Quality | Unit, integration (PostgreSQL) and HTTP tests. GitHub Actions pipeline. End-to-end tests through the user interface (phase 3). | Deployment or a hosted demo. |

## 1\. Purpose

Employee Lifecycle is a system that manages the lifecycle of an employee: hiring, onboarding, activation, temporary inactivation and reactivation, and termination. Its users are HR staff.  
This document describes what the system must do from the user's point of view, in all three phases, and lists the future improvements that are deliberately left out. Technical findings are kept in a separate document, the [Technical Review](technical-review.md).

The MVP is the backend: business rules, persistence and tests. The frontend is phase 2, rebuilt with AI assistance, and end-to-end tests through the user interface are phase 3.

## 2\. How to read this document

* Each use case has an ID (UC-01, UC-02, ...). Open questions (Q-01, ...) and backlog items (B-01, ...) refer back to those IDs.  
* Each use case has two parts. **Specification** is the intended behaviour. **Current state** is what the code on main does as of 12 December 2026; it is brought up to date area by area as the use cases are built.  
* Status values: **Implemented**, **Partial**, **Not implemented**. UC-07 was merged into UC-09 and its ID is retired, as is backlog item B-19 (merged into B-21).

## 3\. Domain reference

### 3.1 Employee statuses

| Status | Meaning |
| :---- | :---- |
| ONBOARDING | Registered, waiting for the contract to start and the work account to be set up. |
| ACTIVE | Contract started and work account set up. |
| INACTIVE | Temporarily not working, with a recorded reason. |
| TERMINATED | Employment ended. |

Allowed transitions (decided in the Technical Review, TQ-02):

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

* When a contract ends without a renewal, the daily contract end job also moves the employee to `TERMINATED` (UC-11).
* `TERMINATED` is final, and nothing returns to `ONBOARDING`.
* A status never changes to the same status.
* Every change goes through a lifecycle action and writes a status history entry.

### 3.2 Reference data

* **Departments** and **offices**: lookup lists, read-only in the MVP.  
* **Contract policies** (rules decided in the Technical Review, TQ-07):
  * A policy is never edited or deleted once it exists.
  * To change terms, a new policy is created and the old one is deactivated.
  * Only active policies are offered at registration.
  * Contracts read their type and duration from their policy, which is safe because the policy never changes.
  * The current policies are in the table below.

| Policy | Duration | Notice period |
| :---- | :---- | :---- |
| Fixed-term 6 months | 6 months | 15 days |
| Fixed-term 12 months | 12 months | 30 days |
| Internship 6 months | 6 months | 15 days |
| Permanent | No end date | Not defined |

## 4\. Use case map

| ID | Use case | Backend | Frontend |
| :---- | :---- | :---- | :---- |
| UC-01 | Search employees | Implemented | Partial |
| UC-02 | Register employee | Implemented | Not implemented |
| UC-03 | View employee details | Partial | Not implemented |
| UC-04 | Edit employee data | Partial | Not implemented |
| UC-05 | Activate employee (automatic account setup) | Partial | Not applicable |
| UC-06 | Retry account setup | Not implemented | Not implemented |
| UC-08 | Inactivate and reactivate employee | Not implemented | Not implemented |
| UC-09 | Terminate employment (immediate) | Partial | Partial |
| UC-10 | Schedule termination | Not implemented | Not implemented |
| UC-11 | Contract decision required | Not implemented | Not implemented |
| UC-12 | Renew contract | Not implemented | Not implemented |

## 5\. Use cases

### UC-01 Search employees

**Goal:** find employees by filter criteria and see the results in a table.  
**Trigger:** the user selects the criteria and applies them.  
**Filter criteria**

* Status: ONBOARDING, ACTIVE, INACTIVE, TERMINATED.  
* Office: one or more offices.  
* Department: one or more departments.

**Filter rules**

* All criteria are optional. No criteria returns all employees.  
* Several values in the same criterion are combined with OR. Different criteria are combined with AND.  
* No match returns an empty table, not an error.

**Results table**

| Column | Content |
| :---- | :---- |
| First name | Employee first name |
| Last name | Employee last name |
| Status | Current lifecycle status |
| Office | Office name |
| Department | Department name |
| Actions | See row actions below |

**Row actions**

* **View details:** opens the employee details (UC-03).  
* **Edit:** opens the employee data for editing (UC-04).  
* **Contract decision required:** a warning icon with the visible text "Contract decision required", shown when the employee's contract needs a decision (UC-11). The tooltip, also shown on keyboard focus, gives the end date: "Contract ends on \[end date\]". Clicking opens the employee details directly on the Contract info tab. Rule for every alert: the visible text says which action is required, and the tooltip gives the reason.  
* **Account setup retry required:** a warning icon with the visible text "Account setup retry required", shown while the employee's account setup request is FAILED (UC-06). The tooltip, also shown on keyboard focus, gives the reason: "Automatic account setup failed after 3 attempts." Clicking opens the employee details on the Employment info tab, where Retry account setup is.

**Current state**

* Backend: implemented. The search accepts the three criteria with the rules above and rejects blank values and unknown parameter names.  
* Frontend: partial. The filters and the table with the five data columns exist. The Actions column has View details and a Delete button. Edit and the contract alert do not exist.  
* The search result carries no contract or account setup information, so neither alert can be shown without a backend change.

### UC-02 Register employee

**Goal:** register a new employee, who starts in ONBOARDING.  
**Trigger:** the user selects Add Employee on the employee list.  
**Form:** three tabs.

| Tab | Field | Input | Rules |
| :---- | :---- | :---- | :---- |
| Personal info | First name | Text | Required |
| Personal info | Last name | Text | Required |
| Personal info | Phone | Text | Required |
| Personal info | Address | Text | Required |
| Employment info | Status | Information | Always ONBOARDING, filled in by the system. Shown as a status badge, the same as in the details view, never as an input. Helper text, shown next to the badge or as a tooltip (also on keyboard focus); exact layout decided when the screens are built: "New employees start in Onboarding. They become Active automatically once the contract starts and the work account is set up." |
| Employment info | Department | Dropdown | Required |
| Employment info | Office | Dropdown | Required |
| Contract info | Contract policy | Dropdown | Required. The frontend builds the label from contract type and duration. |
| Contract info | Start date | Date picker | Required |
| Contract info | Duration | Read-only | Shown in months, from the selected policy. Empty for Permanent. |
| Contract info | End date | Read-only | Calculated by the backend from start date and duration once both are chosen, with the same rule used when the contract is saved. The frontend never sends it. Shows "No end date" for Permanent. |
| Contract info | Notice period | Read-only | Shown in days, from the selected policy. Empty for Permanent. |

**System effects**

* Creates the employee in ONBOARDING.  
* Records a status history entry: ONBOARDING, reason HIRED.  
* Creates the employee's current contract from the selected policy and start date.  
* Registers an account setup request as PENDING with retry count 0\.

**Current state**

* Backend: implemented, with the four effects above in one operation.  
* Backend validation today: names accept letters, spaces, hyphens and apostrophes, up to 100 characters. Phone accepts digits and an optional leading \+, 8 to 20 characters. Address up to 100 characters.  
* Frontend: not implemented. The Add Employee button exists but does nothing, and there is no form.  
* The contract policy lookup already returns duration and notice period, so the form can show them without a backend change.

### UC-03 View employee details

**Goal:** see everything about one employee and reach the lifecycle actions.  
**Trigger:** the user selects View details on the employee list (UC-01).  
**Layout:** three tabs, with the same structure and field order as registration (UC-02) and edit (UC-04). Values are shown as read-only text. An Edit button switches the page to edit mode (UC-04), except for TERMINATED employees.  
**Personal info tab**

* First name, last name, phone and address.

**Employment info tab**

* Status, department and office.  
* Work email: the generated address, or "Not generated yet".  
* Work account setup: shown only while the work email does not exist. It explains why the email is missing.  
* Status history: every status change with its date, reason and author, shown as a timeline.

**Work account setup states**

* Contract not started: Pending. "Starts automatically on \[start date\]."  
* Contract started, setup not finished: Pending. "In progress. The account is set up automatically."  
* Setup failed: Failed. "Automatic account setup failed after 3 attempts." With the Retry account setup button (UC-06).  
* Setup completed: the field is hidden and Work email shows the address.  
* Employment ended before setup completed: Cancelled. "Account setup was cancelled when the employment ended."

**Contract info tab**

* Decision required block, shown only inside the decision window (UC-11).  
* Current contract: contract policy, start date, end date, duration, notice period and the date the decision window opens.  
* Contract history: previous contracts, the current one, and the next one when a renewal is scheduled, shown as a timeline. Each closed contract shows how it ended: renewed, expired, terminated early or not started. The reason for a termination comes from the status history.

**Current state**

* Backend: partial. The details return personal data, email, status, department, office and the current contract. They do not return the account setup state, the decision window, the status history or the other contracts.  
* Frontend: not implemented. The page is an empty placeholder.

### UC-04 Edit employee data

**Goal:** correct or update an employee's data. Status and contract are not changed here.  
**Trigger:** the user selects Edit on the employee list (UC-01) or on the employee details (UC-03). The details page switches to edit mode, with the same three tabs.  
**Editable**

* Personal info: first name, last name, phone and address, with the same validation as registration.  
* Employment info: department and office, as dropdowns.

**Read-only**

* Status. It changes only through the lifecycle actions, including the ones run by the automatic jobs (UC-05, UC-08 to UC-12), so that every change is a valid transition and is recorded in the status history.  
* Work email. It never changes once generated, even when the name is edited.  
* Contract info. A contract is not edited. Ending it early is an immediate termination (UC-09). Continuing it is a renewal (UC-12).

**Rules**

* ONBOARDING, ACTIVE and INACTIVE employees can be edited.  
* TERMINATED employees are read-only and have no Edit action.

**Current state**

* Backend: partial. The update changes names, phone, address, department and office. It also accepts a status and saves it directly, with no transition rule and no history entry.  
* Validation is looser than at registration, and TERMINATED employees can be edited today.  
* Frontend: not implemented.

### UC-05 Activate employee (automatic account setup)

**Goal:** give a new employee a company email and make them ACTIVE once their contract has started.  
**Trigger:** automatic. A scheduled job runs at a configurable interval, 5 minutes by default. There is no user action.  
**Scope:** in the MVP, account setup means assigning a unique company email. No external mailbox or login is created.  
**Eligibility**  
A request is processed when all of these are true:

* The request is PENDING.  
* The employee is ONBOARDING.  
* The employee's current contract has started: its start date is today or earlier.  
* The current contract has not ended.

**On success**

* Generates the work email, following the work email rule below.  
* Sets the employee's email and changes the status to ACTIVE.  
* Records a status history entry: ACTIVE, reason PROVISIONING\_COMPLETED.  
* Marks the request COMPLETED.

**Work email rule**

* The name is first transliterated to Latin letters, so that names in any script give a readable address: Иван Петров becomes ipetrov, Søren Ølsen becomes solsen. Then: first letter of the first name plus the full last name, in lower case, without accents, spaces, hyphens or apostrophes, at company.com. Ana Rita Silva-Costa becomes asilvacosta@company.com.  
* When the address is taken, a number is added: asilvacosta1, asilvacosta2.  
* An address is never reused, even after its employee is terminated.  
* If no letter remains after transliteration, the address is built from the employee id: employee123@company.com. Account setup therefore never fails because of the name.  
* Known limitation: transliteration is not equally good for every script. Cyrillic, Greek and letters such as ø or ł give good results; Japanese kanji may be read as Chinese.

**On failure**

* The employee stays in ONBOARDING.  
* The retry count goes up by one and the error is recorded on the request.  
* Below the maximum number of retries (3), the request stays PENDING and is tried again on the next run.  
* At the maximum, the request becomes FAILED and is no longer tried automatically. Recovery is UC-06.

**Contract ended before account setup succeeded (known edge case)**

* This happens only if account setup keeps failing, or stays FAILED with no manual retry, until the contract's end date.  
* Rule: an employee never stays ONBOARDING after their contract has ended. Account setup never activates an employee whose contract has ended, even after a manual retry.  
* Safety net: the daily contract end job handles it like any contract that ended without a decision. The employee becomes TERMINATED with reason END\_OF\_CONTRACT, the contract closes as expired and the account setup request becomes CANCELLED (UC-11).  
* No prevention mechanism in the MVP. Each failure updates the request (the last error and the number of attempts); prevention is designed only if real failures show it is needed. The README lists this as a known limitation.

**Current state**

* Backend: partial. The success path works as described. The failure path has two known defects (T-03, T-04 in the Technical Review).  
* Eligibility today checks three things: the request is PENDING, the retry count is below 3, and the current contract has started. It does not check that the employee is ONBOARDING or that the contract has not ended, so a terminated employee with a pending request would be activated.  
* The interval is already a configuration property. The maximum number of retries is fixed in the code.  
* Frontend: no screen shows the account setup state. That belongs to UC-03.  
* Work email rule gaps: there is no transliteration, so a name with no letters from a to z once accents are removed, for example a name in a non-Latin alphabet, makes the generation fail on every attempt, and letters such as ø or ł are dropped (Søren becomes sren). See B-22. And another address that starts the same way (jsilvano for jsilva) makes the generator skip the plain address and use jsilva1.

### UC-06 Retry account setup

**Goal:** let the HR user restart account setup after it has FAILED.  
**Trigger:** the user selects Retry account setup on the employee details. The action is available only when the request is FAILED. The Account setup retry required alert on the results table leads there (UC-01).  
**System effects**

* The request goes back to PENDING with retry count 0\.  
* The next job run processes it as in UC-05.

**MVP scope:** included. Without it, an employee whose account setup failed stays in ONBOARDING with no way forward except cancelling the onboarding.  
**Current state**

* Not implemented, in the backend or the frontend.

### UC-08 Inactivate and reactivate employee

**Goal:** record that an active employee is temporarily not working, and record their return.  
**Trigger:** the user selects Inactivate (ACTIVE employees) or Reactivate (INACTIVE employees) on the employee details.  
**Inactivate**

* A dialog asks for a reason, required: On leave, Sick leave, Suspension or Other. Notes are optional.  
* The employee becomes INACTIVE and the status history records the reason and the notes.

**Reactivate**

* After confirmation, the employee becomes ACTIVE and the status history records the reason RETURNED\_TO\_ACTIVE.

**Scope:** no dates and no leave management. See Future improvements.  
**Current state**

* Not implemented, in the backend or the frontend. The reason codes and the notes field already exist in the database.

### UC-09 Terminate employment

**Goal:** end the employment of an employee who is ONBOARDING, ACTIVE or INACTIVE.  
**Trigger:** the user selects the action on the employee details. Its label depends on the status: Cancel onboarding for ONBOARDING employees, Terminate employment for ACTIVE and INACTIVE employees. Both labels run the same action.  
**Dialog**

* Reason, required: Resignation, Dismissal, Mutual agreement or Other. Dismissal covers every termination decided by the employer; its kind (for example just cause or redundancy) goes in the notes. The system is not a legal tool.  
* Notes, optional, and required when the reason is Other. For an ONBOARDING employee the notes are prefilled with "Did not start" and can be edited.  
* For an ONBOARDING employee the dialog says: "This employee has not started yet. Their contract will be closed and their account setup cancelled."

**System effects**

* The employee becomes TERMINATED and the status history records the reason and the notes.  
* The current contract is closed with today's date. A scheduled renewal or termination no longer applies.  
* If the contract has not started yet, it is closed without ever starting and shows as not started in the contract history.  
* For an ONBOARDING employee, an account setup request that is PENDING or FAILED becomes CANCELLED. It is never deleted, and the account setup job never processes it.  
* The same rule applies when the daily contract end job terminates an employee who is still ONBOARDING (UC-11).

**Reporting:** whether the employee ever started is not a reason. The status history shows it: the employee never became ACTIVE.  
**Current state**

* Backend: partial. A delete endpoint sets the employee to TERMINATED from any status, without a reason, a history entry or closing the contract.  
* Frontend: partial. The list has a Delete button that calls it. The button will be removed: termination will be available only on the employee details (B-21).

### UC-10 Schedule termination

**Goal:** end the employment automatically when the current contract ends.  
**Trigger:** the user selects Schedule termination in the decision required block (UC-11) and confirms.  
**Confirmation:** "The employee will remain active until \[end date\]. On that date the contract ends and the employee is automatically marked as terminated."  
**System effects**

* The current contract is marked as scheduled for termination. The decision is taken and the alert disappears.  
* Once the end date has passed, the daily contract end job changes the employee to TERMINATED, records the status history with reason END\_OF\_CONTRACT and closes the contract.

**Scope:** contracts with an end date, at the end of the current contract. Other dates, and Permanent contracts, are outside the MVP: an employee who leaves on another date is terminated on that day with the immediate termination (UC-09). See Future improvements.  
**Current state**

* Backend: not implemented. The contract has a scheduled termination flag, but nothing sets it or acts on it, and there is no job.  
* Frontend: not implemented.

### UC-11 Contract decision required

**Goal:** a decision is taken on every contract with an end date before it expires.  
**Rules**

* Applies to every contract with an end date: Fixed-term and Internship. Permanent contracts never need a decision.  
* The decision window opens on the end date minus the notice period.  
* Inside the window, and until a decision is taken, the employee shows the Contract decision required alert on the list (UC-01) and the decision required block on the Contract info tab (UC-03).  
* The block reads: "This contract ends on \[end date\]. The decision window opened on \[date\]. Choose whether to renew the contract or schedule the employee's termination at the end of the current contract." It has two buttons: Renew contract (UC-12) and Schedule termination (UC-10).  
* Applies to ACTIVE and INACTIVE employees in the same way: an INACTIVE employee is still employed, so the decision is needed.  
* For an employee who is still ONBOARDING, the alert appears too, but the contract can be neither renewed nor scheduled for termination. The block reads instead: "Account setup has not completed. Retry the account setup or cancel the onboarding before deciding on this contract." Its actions are Retry account setup (UC-06) and Cancel onboarding (UC-09). The alert stays until the account setup succeeds or the onboarding is cancelled. If nobody acts, the employee is terminated at the end date by the rule below (see also UC-05).  
* If no decision is taken by the end date, the contract expires: the daily contract end job changes the employee to TERMINATED with reason END\_OF\_CONTRACT. The job covers every current contract that has passed its end date, whatever the employee's status: ONBOARDING, ACTIVE or INACTIVE. An ONBOARDING employee is handled the same way, and their account setup request also becomes CANCELLED.

**Current state**

* Not implemented, in the backend or the frontend. Nothing happens today when a contract reaches its end date.

### UC-12 Renew contract

**Goal:** continue the employment with a new contract when the current one ends.  
**Trigger:** the user selects Renew contract in the decision required block (UC-11).  
**Confirmation:** a dialog shows, read-only, the current contract's end date and the new contract's start date, contract policy, duration, notice period and end date. It has two buttons: Cancel and Confirm renewal.  
**Rules**

* The new contract uses the same contract policy as the current one.  
* The new contract starts the day after the current contract ends.  
* The end date of every contract is its start date plus the duration, minus one day. A 6-month contract that starts on 1 January ends on 30 June, and its renewal starts on 1 July.

**System effects**

* Creates the next contract, which is not yet the current one. The decision is taken and the alert disappears.  
* Once the current contract's end date has passed, the daily contract end job makes the new contract the current one. The employee stays ACTIVE.

**Current state**

* Not implemented. The data model already allows several contracts per employee, with one marked as current.  
* The end date rule in the code today is start date plus duration, without the minus one day.

## 6\. Open questions

All questions were closed by 20 Nov 2026, and their decisions are part of the use cases above. The change log (section 10) records when each one was closed. New questions are added here when they come up.

## 7\. Functional backlog

Gaps between the specification and the current state. Grows as use cases are specified. Items in the Frontend area, and the frontend part of the others, belong to phase 2\.

| ID | Use case | Item | Area |
| :---- | :---- | :---- | :---- |
| B-01 | UC-01 | Add the Edit action to the results table | Frontend |
| B-02 | UC-01, UC-11 | Show the contract decision alert, with the end date in a tooltip and a link to the Contract info tab | Backend and frontend |
| B-03 | UC-02 | Build the registration form with three tabs | Frontend |
| B-04 | UC-02 | Show duration, calculated end date and notice period automatically, read-only | Frontend |
| B-05 | UC-03 | Build the employee details view, including the status history timeline. Today it is an empty placeholder. | Frontend |
| B-06 | UC-02 | Remove the label from the contract policy response; the frontend builds it | Backend |
| B-07 | UC-05 | Process an account setup request only when its employee is ONBOARDING | Backend |
| B-08 | UC-06 | Add the Retry account setup action: endpoint and button on the employee details | Backend and frontend |
| B-09 | UC-02 | Add an end date preview endpoint: given a contract policy and a start date, it returns the end date | Backend |
| B-10 | UC-03 | Return the account setup state and the status history in the employee details | Backend |
| B-11 | UC-02, UC-12 | Change the end date rule to start date plus duration, minus one day | Backend |
| B-12 | UC-11 | Calculate the decision window (end date minus notice period) and return it in the search and in the employee details | Backend |
| B-13 | UC-03, UC-11 | Build the Contract info tab: decision required block, current contract and contract history timeline | Frontend |
| B-14 | UC-12 | Renew contract: create the next contract with the same policy, starting the day after the current one ends | Backend and frontend |
| B-15 | UC-10 | Schedule termination at the end of the current contract | Backend and frontend |
| B-16 | UC-10, UC-11, UC-12 | Add the daily contract end job: terminate when scheduled or undecided, or switch to the renewed contract | Backend |
| B-17 | UC-04 | Remove status from the edit request, reject edits to TERMINATED employees and align validation with registration | Backend |
| B-18 | UC-04 | Add edit mode to the employee details page | Frontend |
| B-20 | UC-08 | Add the Inactivate (reason and notes) and Reactivate actions | Backend and frontend |
| B-21 | UC-09 | Terminate employment (labelled Cancel onboarding for ONBOARDING employees) with a reason, a status history entry, contract closure and cancellation of a pending account setup, replacing the delete endpoint and the Delete button on the list | Backend and frontend |
| B-22 | UC-05 | Work email rule: transliterate names to Latin letters before building the address (ICU4J), fall back to the employee id when no letter remains, and fix the generator skipping the plain address when a similar one exists | Backend |
| B-23 | UC-02 | Contract policies: add an active flag, return only active policies to registration, and enforce immutability (no update or delete, @Immutable entity, insert-only seed) | Backend |
| B-24 | UC-01, UC-06 | Return the account setup state in the search results and show the Account setup retry required alert, with tooltip and a link to the Employment info tab | Backend and frontend |

## 8\. Future improvements

Outside the three phases.

* Change the contract policy when renewing a contract. In the MVP a renewal keeps the same policy. The data model already allows it (a closed contract is recorded as superseded, not renewed); only the screen label changes, for example "Converted to Permanent" instead of "Renewed".  
* Undo a contract decision, a scheduled termination or a renewal, before the end date.  
* Detailed account setup history: each attempt, manual retries, timestamps and failure details.  
* Leave and absence management. The MVP only supports inactivating and reactivating an employee with a reason.  
* Pagination and ordering of the search results.  
* Schedule a termination for any date, for example a resignation with notice on a Permanent contract, or leaving before the end of a fixed-term contract. Needs its own rules: valid dates, a date after the contract end, cancelling the schedule.  
* A global alerts screen: every employee whose account setup failed and every contract that needs a decision, in one place. In the MVP the alerts are shown on the results table.  
* Deployment: a pipeline that publishes the application, or a hosted demo.  
* Mutation testing with PIT, to check that the tests catch real bugs (T-44 in the Technical Review).  
* Manage contract policies in the application: create new ones and deactivate old ones. Policies stay immutable.

## 9\. Test strategy and continuous integration

Applies to all three phases. A backlog item is done only when its tests exist.

* Unit tests for the pure rules: end date, decision window, work email and status transitions.  
* Integration tests on PostgreSQL (Testcontainers) for the lifecycle actions, the jobs and the search.  
* HTTP tests (MockMvc) for request binding, validation and error responses.  
* End-to-end tests through the user interface (Playwright) are phase 3, once the frontend is rebuilt: a small set of lifecycle journeys, such as register, automatic activation and terminate.  
* Coverage will be reported (T-30 in the Technical Review), but the target is the rules above, not a percentage.  
* No tests that only mock the repository and repeat the implementation.  
* Continuous integration: a GitHub Actions pipeline builds and tests the backend on every push to main and on every pull request. The frontend joins the pipeline in phase 2\. It must stay green, and the README shows its status.

## 10\. Change log

| Date | Change |
| :---- | :---- |
| 14 Nov 2026 | First version: use cases UC-01 to UC-12, open questions, functional backlog, future improvements, test strategy and scope table. Closed Q-01, Q-03, Q-04, Q-07, Q-09 and Q-12. Technical findings moved to the Technical Review. |
| 17 Nov 2026 | Closed Q-02, Q-05, Q-06, Q-08, Q-10, Q-16 and Q-17: status badge on registration, alerts on the results table, termination reasons, immutable contract policies (B-23, B-24). UC-07 merged into UC-09. |
| 19 Nov 2026 | End-to-end tests moved to Future improvements. |
| 20 Nov 2026 | Closed Q-11, Q-13, Q-14 and Q-15: contract end safety net, contract decisions for ONBOARDING employees, scheduled termination at contract end, work email transliteration. All questions closed: functional baseline closed. |
| 12 Dec 2026 | Scope in three phases (backend MVP, frontend, end-to-end tests), with end-to-end tests back in scope as phase 3. Code baseline moved to 12 December 2026. Reviewed and published in the repository with the README. |
