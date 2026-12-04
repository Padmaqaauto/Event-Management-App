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
- Prevent accepted invitations from exceeding event capacity.
- View upcoming events.
- View participants invited to an event.
- View events for a participant.
- Display accepted participants for an event.
- Store and retrieve data through PostgreSQL and JDBC.
- Interact through a numbered console menu.

A web interface, Spring/Spring MVC, Tomcat deployment, WAR packaging, authentication, authorization, and cross-interface testing are **not required by the original assignment**.

## Implemented Console Features

The console menu provides:

1. Register Participant
2. Create Event
3. Update Event
4. Delete Event
5. Invite Participant to Event
6. Update Invitation Status
7. View Upcoming Events
8. View Participants and Invitations for an Event
9. View Events for a Participant
10. View Attendance List
11. View All Participants
12. Register Organizer
0. Exit

The implemented domain model uses `Participant`, `IndividualParticipant`, and `OrganizationParticipant`. An organization is represented by organization information stored with an organization participant; the implementation does not require a separate organization CRUD module or organization entity.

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

The database design document and UML documentation describe the intended and implemented relationships. `schema.sql` should be reviewed and corrected before relying on it as an executable database initialization script.

## Configuration

Database properties are loaded from:

- `src/main/resources/application.properties`
- `src/main/resources/application-local.properties`

Environment variables take precedence:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Database credentials must not be committed to Git.

## Build

Use Java 25 and Maven:

```powershell
mvn clean verify
```

The project is configured as a standard JAR:

```powershell
mvn package
```

If Maven cannot find Java 25, install or select JDK 25 and verify the active JDK with `java --version`.

## Run the Console Application

```powershell
mvn exec:java
```

The PostgreSQL database must be available and the database credentials must be configured before starting the application.

## Tests

JUnit tests cover domain models, services, JDBC repositories, organizer retrieval, and some database transaction behavior.

JDBC repository integration tests use a separate PostgreSQL database named `event_management_test` at `localhost:5434`. A test-only safety guard checks the configured JDBC URL before a test can open a connection and rejects any database other than `event_management_test`. The four JDBC repository test classes create their own fixtures, use generated database IDs, and clean up only those fixtures, respecting foreign-key order.

Set the test URL in PowerShell before running the JDBC tests:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5434/event_management_test'
mvn '-Dtest=JdbcEventRepositoryTest,JdbcInvitationRepositoryTest,JdbcOrganizerRepositoryTest,JdbcParticipantRepositoryTest' test
```

Configure `DB_USERNAME` and `DB_PASSWORD` in the environment as usual; never put the password in the command or source files. Apply `src/main/resources/schema.sql` to the test database before the first run. Do not point integration tests at `event_management` or another database.

Unit and model tests do not require persistent database records. The existing `ConsoleMenuTest` and `EventManagementApplicationTest` classes do not contain meaningful test cases.

## Project Documentation

| Document | Purpose |
|---|---|
| `docs/REQUIREMENTS.md` | Assignment-aligned requirements and business rules |
| `docs/APP_FLOWCHART.md` | Console application workflows |
| `docs/UML_DOMAIN_MODEL.md` | Actual domain classes and relationships |
| `docs/DATABASE_DESIGN.md` | PostgreSQL tables and constraints |
| `docs/IMPLEMENTATION.md` | Implementation progress and verification |
| `docs/PROJECT_OVERVIEW.md` | Project background and scope |
| `docs/PROJECT_CHECKLIST.md` | Implementation checklist |
| `docs/TEST_PLAN.md` | Unit, repository, and console test approach |
| `docs/PROJECT_DOCUMENTATION_CHECKLIST.md` | Documentation review checklist |

## Optional Future Enhancements

The following are outside the mandatory instructor scope:

- Browser-based interface
- Spring MVC or Jakarta Servlets
