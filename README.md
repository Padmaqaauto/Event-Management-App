# Event Management System

A standalone Java console application for a community center to manage events, participants, invitations, and attendance.

The application uses Java 25, Maven, PostgreSQL, and JDBC. It follows a layered Model/Repository/JDBC/Service/Console architecture.

## Instructor Assignment Scope

The mandatory application scope is a **console-based Event Management System**. Staff must be able to:

- Register individual participants and representatives of companies or organizations.
- Create, update, delete, and retrieve events.
- Record event title, description, start/end date and time, location, and maximum capacity.
- Invite participants to events.
- Update invitations to `PENDING`, `ACCEPTED`, or `DECLINED`.
- Prevent duplicate invitations for the same participant and event.
- Participant and organizer email addresses are independently unique,
  case-insensitively; duplicates are reported as soon as the email field is
  entered. Participant phone numbers must contain exactly 10 local digits
  (the default country code is +46); common display formatting and an optional
  +46 prefix are accepted. Phone numbers are unique within participant records
  after normalization; organizers do not store phone numbers. Event titles are
  not unique.
- Prevent accepted invitations from exceeding event capacity.
- View upcoming events.
- View participants invited to an event.
- View events for a participant.
- Display accepted participants for an event.
- Store and retrieve data through PostgreSQL and JDBC.
- Interact through a numbered console menu.

A web interface, Spring/Spring MVC, Tomcat deployment, WAR packaging, authentication, authorization, and cross-interface testing are **not required by the original assignment**.

This repository's current deliverable is the standalone console application. Retained `ui.web` source and resource files are non-started, out-of-scope scaffolding; they are not a working required web application.

## Implemented Console Features

The console menu provides:

1. Register Participant
2. Create Event
3. Update Event
4. Delete Event
5. Invite Participant to Event
6. Update Invitation Status
7. View Upcoming Events (including available spots)
8. View Participants and Invitations for an Event
9. View Events for a Participant
10. View Attendance List
11. View All Participants
12. Register Organizer
0. Exit

Option 8, **View Participants and Invitations for an Event**, offers filters for all invitations or only `PENDING`, `ACCEPTED`, or `DECLINED` invitations.

The implemented domain model uses `Participant`, `IndividualParticipant`, and `OrganizationParticipant`. An organization is represented by organization information stored with an organization participant; the implementation does not require a separate organization CRUD module or organization entity.

Event creation requires a nonblank description and a start time in the future;
the end must follow the start. Event updates may preserve an unchanged
historical schedule, but a changed schedule must start in the future. Capacity
cannot be reduced below the number of accepted invitations. Console validation
reports invalid fields before requesting the next field where possible.

## Architecture

```text
ConsoleMenu / ConsoleMenuRunner
             |
             v
          Services
             |
             v
Repository Interfaces
             |
             v
JDBC Repository Implementations
             |
             v
DatabaseConnection / PostgreSQL
```

Main packages:

- `model`: domain classes and `InvitationStatus`
- `repository`: repository interfaces
- `repository.jdbc`: JDBC implementations
- `service`: application rules and orchestration
- `database`: database configuration and connection management
- `ui.console`: menu and console application
- `exception`: application exception types

## Technology

| Technology | Use |
|---|---|
| Java 25 | Application language |
| Maven | Build and dependency management |
| PostgreSQL | Persistent relational storage |
| JDBC | SQL database access |
| JUnit 5 | Unit and integration testing |
| GitHub Actions | Automated Maven build |

Mockito is not currently declared in `pom.xml`; existing service tests use fake repository implementations.

## Database

The application uses the `event_management` PostgreSQL database.

The implemented JDBC repositories expect these main tables:

| Table | Purpose |
|---|---|
| `organizer` | Event responsible contacts |
| `event` | Events |
| `participants` | Individuals and organization participants |
| `invitations` | Participant-event invitations and statuses |

Schema and application connection configuration must match `src/main/resources/schema.sql`, `application.properties`, and `application-local.properties`.

Create the database, then apply `src/main/resources/schema.sql` to initialize its tables and constraints. The SQL file defines the organizer, event, participants, and invitations tables. `CREATE TABLE IF NOT EXISTS` does not migrate an already existing table; review existing databases before applying schema changes.

For example, with PostgreSQL command-line tools installed:

```powershell
createdb -p 5434 event_management
psql -p 5434 -d event_management -f src/main/resources/schema.sql
```

## Configuration

Database properties are loaded from:

- `src/main/resources/application.properties`
- `src/main/resources/application-local.properties`

Environment variables take precedence:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Database credentials must not be committed to Git.

For example, set the connection values in the PowerShell session used to launch the program. Replace placeholders locally; do not put real passwords in documentation or source control:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5434/event_management'
$env:DB_USERNAME = '<your-database-user>'
$env:DB_PASSWORD = '<your-database-password>'
```

## Build

Use Java 25 and Maven. To create the JAR without running tests:

```powershell
mvn -DskipTests package
```

For full build and test verification, first configure the dedicated test database described below, then run:

```powershell
mvn clean verify
```

If Maven cannot find Java 25, install or select JDK 25 and verify the active JDK with `java --version`.

## Run the Console Application

```powershell
mvn exec:java
```

The PostgreSQL database must be available and configured credentials are required for database-backed menu operations.

## Tests

JUnit 5 tests cover domain models and service behavior. The JDBC repository test classes exercise real persistence, constraints, transaction rollback, and concurrent acceptance when run against the dedicated local test database.

The JDBC tests must use `event_management_test` at `localhost:5434`. `TestDatabaseSupport` validates the URL and refuses other database endpoints before test SQL can run. Create this test database and apply `src/main/resources/schema.sql` to it before the first integration run.

Set the test database URL in PowerShell before running JDBC tests:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5434/event_management_test'
mvn '-Dtest=JdbcEventRepositoryTest,JdbcInvitationRepositoryTest,JdbcOrganizerRepositoryTest,JdbcParticipantRepositoryTest' test
```

Configure `DB_USERNAME` and `DB_PASSWORD` through environment variables in the same PowerShell session. Never put the password in the command or source files. Do not point integration tests at `event_management` or any database containing user data.

Run model and service tests without JDBC database access:

```powershell
mvn '-Dtest=EventTest,InvitationTest,ParticipantTest,EventServiceTest,InvitationServiceTest,OrganizerServiceTest,ParticipantServiceTest,TestDatabaseSupportTest' test
```

See `docs/TEST_PLAN.md` for test scope and execution evidence.

The GitHub Actions workflow sets up JDK 25 and runs `mvn clean verify`, but does not provide a PostgreSQL test service or test-database credentials. In the latest run #146 (2026-12-04 13:39 UTC, commit `a38eb5b`), 196 tests were reported, with 0 failures, 0 errors, and 53 skipped; all skipped tests belong to the four JDBC repository integration suites. Do not interpret skipped JDBC tests as passed. See the test plan for the separate historical local PostgreSQL verification and console smoke-test limitations.

## 📚 Project Documentation

### Project Overview

- [Project Overview](docs/PROJECT_OVERVIEW.md) — Background, assignment scope, architecture, and learning outcomes.
- [Project Summary](docs/PROJECT_SUMMARY.md) — Concise description of capabilities, technology, and project status.
- [Project Completion Report](docs/PROJECT_COMPLETION_REPORT.md) — Requirement evidence, console menu workflows, database design, and verification history.

### Requirements and Planning

- [Requirements](docs/REQUIREMENTS.md) — Assignment requirements, business rules, and implementation evidence.
- [Implementation](docs/IMPLEMENTATION.md) — Development phases, implementation progress, and verification activities.
- [Project Checklist](docs/PROJECT_CHECKLIST.md) — Implementation, database, testing, and scope checklist.

### Architecture and Design

- [Application Flowchart](docs/APP_FLOWCHART.md) — Console startup and operation workflows.
- [UML Domain Model](docs/UML_DOMAIN_MODEL.md) — Domain model plus repository, service, and application diagrams.
- [Database Design](docs/DATABASE_DESIGN.md) — PostgreSQL tables, relationships, constraints, and transaction behavior.

### Testing and Quality

- [Test Plan](docs/TEST_PLAN.md) — Unit and JDBC integration coverage, database isolation, and test execution instructions.
- [Project Documentation Checklist](docs/PROJECT_DOCUMENTATION_CHECKLIST.md) — Documentation, setup, architecture, and verification review checklist.

### Final Submission

- [Final Submission Checklist](docs/FINAL_SUBMISSION_CHECKLIST.md) — Assignment compliance, evidence, and submission readiness checklist.

## Optional Future Enhancements

The following are outside the mandatory instructor scope:

- Browser-based interface
- Spring MVC or Jakarta Servlets
