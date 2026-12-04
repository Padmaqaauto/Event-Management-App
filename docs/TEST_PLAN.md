# Test Plan - Event Management System

> **Verification limitations:** The historical local database-backed verification and the latest CI result are different runs. The local run passed all 196 tests against the isolated PostgreSQL test database. CI run #146 reported 196 tests but skipped 53 JDBC integration tests because the workflow does not provide a PostgreSQL test service or test-database credentials. Skipped tests are not passed tests. The documented console smoke test verifies startup and exit only; it is not automated menu-by-menu end-to-end testing. None of these historical tests were rerun during the documentation correction.

## 1. Scope

Testing focuses on the standalone console application:

- Domain validation.
- Participant, event, invitation, and organizer services.
- JDBC repositories and PostgreSQL persistence.
- Duplicate invitation prevention.
- Invitation status and capacity behavior.
- Transaction commit/rollback and concurrent acceptance.
- Console dispatch and recoverable input-error handling (inspected; individual workflows are not covered by automated end-to-end tests).
- Maven build verification.

Browser, Tomcat, Spring, MockMvc, authentication, and cross-interface testing are outside the assignment scope.

## 2. Test Framework

- JUnit 5.
- Maven Surefire through `mvn test` / `mvn verify`.
- PostgreSQL integration database for JDBC repository tests.
- Fake repository implementations for isolated service tests.

Mockito is not currently configured in `pom.xml`.

## 3. Unit Test Areas

### Participant

- Individual participant creation and validation.
- Organization participant creation and validation.
- Polymorphic display names.
- Invalid names, email, phone, and participant IDs.

### Event

- Valid event creation.
- Blank title/location validation.
- Null start/end validation.
- End-before/equal-start validation.
- Zero/negative capacity validation.
- Retrieved-event constructor validation.

### Invitation

- New invitations start as `PENDING`.
- Valid enum values.
- Status updates.
- Filtering event invitations by each supported status and preserving the all-status listing.
- Duplicate invitation rejection.
- Capacity available/full behavior.
- Available spots are recalculated after an invitation status changes.
- Already-accepted invitation behavior.
- Available places calculation.

### Event and Organizer Services

- CRUD operations.
- Missing records.
- Upcoming-event filtering and chronological sorting.
- Organizer retrieval.

## 4. Repository Integration Areas

Repository tests use the isolated PostgreSQL database `event_management_test` at `localhost:5434`. The shared test-only helper `se.lexicon.eventmanagement.testutil.TestDatabaseSupport` validates the configured JDBC URL before returning a `DatabaseConnection`; it rejects missing, malformed, or unexpected URLs, including the application database `event_management`. This restriction is test-only and does not change production connection configuration.

Before running the JDBC repository tests:

1. Create `event_management_test` and apply `src/main/resources/schema.sql`.
2. Set `DB_URL` to `jdbc:postgresql://localhost:5434/event_management_test`.
3. Configure `DB_USERNAME` and `DB_PASSWORD` securely through environment variables.
4. Run the integration tests:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5434/event_management_test'
mvn '-Dtest=JdbcEventRepositoryTest,JdbcInvitationRepositoryTest,JdbcOrganizerRepositoryTest,JdbcParticipantRepositoryTest' test
```

Do not run these tests against `event_management` or any database containing user data. The tests create their own fixtures with generated IDs and clean up only those records. Event and invitation fixtures delete dependent events/invitations before their organizer and participant fixtures.

Repository integration coverage includes:

- Participant insert, update, find, list, and delete.
- Event insert, update, find, list, and delete.
- Organizer retrieval.
- Invitation insert, find, list, update, and delete.
- Duplicate event-participant pair prevention.
- Foreign-key behavior.
- Cascade delete behavior.
- Accepted invitation capacity transaction.
- Transaction rollback.
- Concurrent acceptance of the final available place.

Integration tests must not use personal or demonstration database records. If `DB_URL` is missing or points anywhere other than the approved test database endpoint, the safety guard fails before test SQL can execute.

## 5. Console Test Scenarios

The console dispatch and workflows were inspected in `ConsoleMenuRunner`. The only documented console execution is an exit-only smoke run using input `0`; it displayed the menu and exited normally without invoking a database operation. It is not automated menu-by-menu end-to-end testing.

Console menu options and their service workflows are documented in `PROJECT_COMPLETION_REPORT.md`.
## 6. Data Integrity Scenarios

Database tests should verify:

- Participant email and phone validation.
- Participant type constraints.
- Individual and organization participant field rules.
- Event capacity greater than zero.
- Event end time later than start time.
- Unique `(event_id, participant_id)` invitations.
- Supported invitation status values.
- Event and participant foreign keys.
- Cascade deletion for invitations.

## 7. Verification Evidence and Current Test Status

### Historical local database-backed verification

During the available-spots implementation associated with PR #46 (the exact local test execution date is not independently recorded), `mvn clean verify` reported **196 passed, 0 failures, 0 errors, and 0 skipped**. It ran against the dedicated isolated PostgreSQL test database. This is historical local evidence, not a test run performed during the documentation correction.

### Latest GitHub Actions run #146

- **Date/time:** 2026-12-04 13:39 UTC
- **Commit:** `a38eb5b`
- **Result:** 196 tests reported, 0 failures, 0 errors, **53 skipped**
- **Skipped tests:** All 53 belong to `JdbcEventRepositoryTest`, `JdbcInvitationRepositoryTest`, `JdbcOrganizerRepositoryTest`, and `JdbcParticipantRepositoryTest`.

The workflow configures JDK 25 and runs `mvn --batch-mode --no-transfer-progress clean verify`, but it does not configure a PostgreSQL service or test-database credentials. `TestDatabaseSupport` aborts the JDBC integration tests when required database configuration is unavailable. The CI job and JAR artifact upload succeeded, but the skipped JDBC tests must not be described as passed.

### Other historical targeted verification

A separate model/service/database-URL safety selection was recorded on December 4, 2026, using the available JDK 27 runtime: **137 tests, 0 failures, 0 errors, 0 skipped**. This was not a full Java 25 verification and is not the latest CI result.

The required JDBC test endpoint is `jdbc:postgresql://localhost:5434/event_management_test`. FR-10 implementation is present; its local integration-test evidence is historical, while the latest CI run skipped the JDBC suites.

### Sorting and console coverage limitations

`EventService.getUpcomingEvents()` sorts by `Event::getStartDateTime`, whose `LocalDateTime` comparison includes date and time. `EventServiceTest` verifies chronological ordering across dates. A direct test for two events on the same date with different start times was not identified; this is a test coverage limitation, not a missing production feature.

The console smoke test verifies application startup, menu display, and exit using option `0` only. It does not execute individual menu workflows or serve as automated menu-by-menu end-to-end testing. Web-controller tests are outside the console assignment.
