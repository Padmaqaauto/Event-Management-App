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

Repository tests should use a disposable PostgreSQL test database:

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

Integration tests must not use personal or demonstration database records. Tests that insert/delete records must clean up their own fixtures.

## 5. Console Test Scenarios

Required console scenarios:

- Main menu starts and exits normally.
- Invalid menu choices display an understandable message.
- Text where an ID or capacity is expected is handled without terminating the application.
- Individual participant registration succeeds.
- Organization participant registration succeeds.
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

The project contains meaningful JUnit tests for models and services and repository integration test classes.

The following test classes are currently empty and provide no coverage:

- `EventManagementApplicationTest`
- `ConsoleMenuTest`
- `GlobalExceptionHandlerTest`
- Web controller test placeholders

Before a passing build is documented, tests must be executed with a Java 25 toolchain and an approved test database.
