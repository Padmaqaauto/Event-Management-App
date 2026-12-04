# Test Plan - Event Management System

## 1. Scope

Testing focuses on the standalone console application:

- Domain validation.
- Participant, event, invitation, and organizer services.
- JDBC repositories and PostgreSQL persistence.
- Duplicate invitation prevention.
- Invitation status and capacity behavior.
- Transaction commit/rollback and concurrent acceptance.
- Console menu workflows and recoverable input errors.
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
- Duplicate invitation rejection.
- Capacity available/full behavior.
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

Required console scenarios:

- Main menu starts and exits normally.
- Invalid menu choices display an understandable message.
- Text where an ID or capacity is expected is handled without terminating the application.
- Individual participant registration succeeds.
- Organization participant registration succeeds.
- Organizer registration succeeds and returns an ID usable for event creation.
- Event creation and update validate input.
- Event deletion asks for confirmation.
- Duplicate invitation is rejected.
- Capacity-full invitation acceptance is rejected.
- Missing event, participant, or invitation IDs are handled.
- Database/application exceptions return the user to the menu.
- All 11 menu operations call the intended service methods.

The current `ConsoleMenuTest` class is empty and does not provide this coverage.

## 6. Data Integrity Scenarios

Database tests should verify:

- Participant email uniqueness.
- Participant type constraints.
- Individual and organization participant field rules.
- Event capacity greater than zero.
- Event end time later than start time.
- Unique `(event_id, participant_id)` invitations.
- Supported invitation status values.
- Event and participant foreign keys.
- Cascade deletion for invitations.

## 7. Current Test Status

The project contains meaningful JUnit tests for models and services and repository integration test classes. On December 4, 2026, the four JDBC repository classes ran against `event_management_test`: 51 tests passed with no failures, errors, or skips.

The following test classes are currently empty and provide no coverage:

- `EventManagementApplicationTest`
- `ConsoleMenuTest`
- `GlobalExceptionHandlerTest`
- Web controller test placeholders

Before a passing build is documented, tests must be executed with a Java 25 toolchain and an approved test database.
