# 📋 Requirements — Event Management System

## 🎯 1. Project Purpose

The Event Management System is a console-based application designed to help community center staff manage events and their participants.

Staff can register individuals and organization representatives, create events, invite participants, manage invitation responses, and view attendance information.

The application stores and retrieves information using a relational database through SQL and JDBC.

> **Project scope:** This assignment focuses on a Java console application. A web interface, authentication, and web deployment are outside the mandatory scope.

## ⚙️ 2. Functional Requirements

### 👥 FR-01: Register Participants

The system shall allow staff to register participants.

Supported participant types:
- Individual participants.
- Representatives of companies or organizations.

### 📅 FR-02: Create and Manage Events

The system shall allow staff to create and manage events.

An event shall contain:
- Title.
- Description.
- Start date and time.
- End date and time.
- Location (room or address).
- Maximum participant capacity.

### ✉️ FR-03: Invite Participants

The system shall allow staff to invite registered participants to an event.

A newly created invitation shall have the status `PENDING`.

### 🔄 FR-04: Update Invitation Status

The system shall allow invitation statuses to be updated.

Supported statuses:
- `PENDING`
- `ACCEPTED`
- `DECLINED`

### 🚫 FR-05: Prevent Duplicate Invitations

The system shall prevent the same participant from being invited more than once to the same event.

### 👤 FR-06: Prevent Event Overbooking

The system shall prevent the number of accepted invitations from exceeding the event's maximum participant capacity.

### 📆 FR-07: View Upcoming Events

The system shall display upcoming events.

### 📋 FR-08: View Participants Invited to an Event

The system shall display the participants invited to a selected event.

### 🔎 FR-09: View Events for a Participant

The system shall display the events to which a selected participant has been invited.

### 🗄️ FR-10: Store and Retrieve Data Using SQL and JDBC

The system shall store and retrieve application data using a relational database and JDBC.

The application shall support the necessary database operations, including:
- Inserting records.
- Updating records.
- Deleting records.
- Retrieving records.

### 💻 FR-11: Provide a Console Menu

The system shall allow staff to interact with the application through a menu-driven console interface.

## 📐 3. Business Rules and Validation

The following rules support the functional requirements:

| ID | Business Rule |
|---|---|
| BR-01 | Event capacity must be greater than zero. |
| BR-02 | An invitation must belong to an event and a participant. |
| BR-03 | A new invitation starts with `PENDING` status. |
| BR-04 | The same participant cannot receive duplicate invitations for the same event. |
| BR-05 | Only invitations with `ACCEPTED` status count towards event capacity. |
| BR-06 | The number of accepted invitations must not exceed event capacity. |
| BR-07 | Invitation status must be one of the supported statuses: `PENDING`, `ACCEPTED`, or `DECLINED`. |

## 🧩 4. Domain Modeling and Object-Oriented Programming

The application shall use an appropriate object-oriented domain model to represent the event management scenario.

The implementation shall demonstrate:

- Encapsulation through appropriately defined classes and fields.
- Abstraction through suitable interfaces and class responsibilities.
- Polymorphism where appropriate to the domain model.
- Correct relationships between events, participants, invitations, and organizers.
- Meaningful class and method names following Java naming conventions.
- Focused classes with clear responsibilities.
- Comments explaining the purpose of classes, methods, and important logic.

A UML class diagram shall represent the application's domain model and its relationships.

## 🔄 5. Collections and Functional Programming

The application shall demonstrate the use of Java Collections, Streams, and Lambda expressions where appropriate.

Examples include:

- Filtering upcoming events.
- Searching invitations by status.
- Sorting events by date and time.
- Listing available event places based on accepted invitations.

## 🗃️ 6. Database Integration

The application shall use SQL and JDBC to communicate with a relational database.

The implementation shall demonstrate:

- Creating and managing the database structure.
- Connecting the Java application to the database.
- Inserting, updating, deleting, and retrieving records.
- Using appropriate SQL statements for database operations.
- Managing relationships between related records.

Suggested database entities include:
- Participants.
- Events.
- Invitations.

Additional tables may be used where required by the implemented domain model.

## 🧹 7. Code Quality and Exception Handling

The application shall follow clean coding practices:

- Use readable and maintainable Java code.
- Give classes and methods clear responsibilities.
- Use appropriate exception handling.
- Avoid unnecessary or unused code.
- Validate relevant input and domain data.
- Provide understandable feedback when operations fail.

## 🌿 8. Version Control

The project shall use Git for version control.

The development process shall demonstrate:

- Maintaining the project in a Git repository.
- Making frequent, meaningful commits.
- Using clear commit messages.
- Creating at least one separate development branch and merging it into the main branch.

## ✅ 9. Acceptance Criteria

The matrix records implementation evidence and test evidence separately. A feature is not treated as database-verified merely because its repository or test class exists.

| ID | Original functional requirement | Status | Implementation evidence | Test evidence |
|---|---|---|---|---|
| FR-01 | Register individual participants and organization representatives. | COMPLETE | `ConsoleMenuRunner.registerParticipant()` (option 1); `ParticipantService.registerParticipant()`; `JdbcParticipantRepository.save()` maps both participant subtypes. | `ParticipantTest` and `ParticipantServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-02 | Create and manage events with title, time range, location, and capacity. | COMPLETE | `ConsoleMenuRunner.createEvent()`, `updateEvent()`, and `deleteEvent()` (options 2–4); `Event` validates the time range and positive capacity; `EventService`; `JdbcEventRepository`. | `EventTest` and `EventServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-03 | Invite registered participants to an event. | COMPLETE | `ConsoleMenuRunner.createInvitation()` (option 5); `InvitationService.createInvitation()`; `InvitationRepository.save()` and `JdbcInvitationRepository.save()`. | `InvitationTest` and `InvitationServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-04 | Update invitation status to accept or decline. | COMPLETE | `ConsoleMenuRunner.updateInvitationStatus()` (option 6); `InvitationService.updateInvitationStatus()`; transactional `JdbcInvitationRepository.update()`. | `InvitationServiceTest` covers service behavior; JDBC transaction coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-05 | Prevent duplicate invitations for the same participant and event. | COMPLETE | Duplicate check in `InvitationService.createInvitation()`; `uq_invitation_event_participant` in `schema.sql`. | `InvitationServiceTest` covers the service check; JDBC duplicate-insert coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-06 | Prevent accepted participants exceeding event capacity. | COMPLETE | `InvitationService.updateInvitationStatus()` checks accepted count; `JdbcInvitationRepository.update()` locks the event row and validates capacity within a transaction. | `InvitationServiceTest` covers capacity boundaries; JDBC rollback/concurrent-acceptance coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-07 | View all upcoming events. | COMPLETE | `ConsoleMenuRunner.displayUpcomingEvents()` (option 7) calls `EventService.getUpcomingEvents()`, which filters future start times and sorts with `Event::getStartDateTime`; the console displays available spots using `InvitationService.getAvailableSpots(Event)`. | `EventServiceTest.getUpcomingEventsShouldReturnEventsInChronologicalOrder()` and `getEventsSortedByStartDateShouldReturnChronologicalOrder()` cover ordering across dates. A direct same-date/different-time test was not identified. `InvitationServiceTest` covers available spots. |
| FR-08 | View invitations and participants for a selected event. | COMPLETE | `ConsoleMenuRunner.displayParticipantsForEvent()` (option 8) calls `InvitationService.filterInvitationsByStatus(List<Invitation>, InvitationStatus)` for PENDING, ACCEPTED, or DECLINED; ALL shows the unfiltered invitations. | `InvitationServiceTest` covers each status filter; `JdbcInvitationRepository.findByEventId()` lookup was exercised in historical local verification and skipped in CI run #146. |
| FR-09 | View events associated with a selected participant. | COMPLETE | `ConsoleMenuRunner.displayEventsForParticipant()` (option 9); `InvitationService.getInvitationsByParticipantId()` resolves the related events. | `InvitationServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-10 | Store and retrieve data using SQL and JDBC. | COMPLETE | JDBC repositories and `schema.sql` implement persistence, generated IDs, constraints, and relationships. | Historical local `mvn clean verify` during available-spots implementation (PR #46; exact local execution date not independently recorded): 196 passed, 0 failures, 0 errors, 0 skipped against isolated PostgreSQL. Latest CI run #146 (2026-12-04 13:39 UTC, commit `a38eb5b`): 196 reported, 0 failures, 0 errors, 53 skipped; all skipped tests are from the four JDBC repository suites. |
| FR-11 | Interact through a console menu. | COMPLETE | `ConsoleMenu.display()` lists options 0–12; `ConsoleMenuRunner.run()` dispatches each operation; the application starts at `EventManagementApplication.main()`. | The recorded console smoke run displayed the menu and exited normally using option `0`; it did not verify individual menu workflows end-to-end. |

### Compliance notes

- **Historical local verification:** During the available-spots implementation (PR #46; exact local run date not independently recorded), `mvn clean verify` reported 196 passed, 0 failures, 0 errors, and 0 skipped using the dedicated isolated PostgreSQL test database.
- **Latest CI evidence:** GitHub Actions run #146 completed on 2026-12-04 at 13:39 UTC for commit `a38eb5b`. It reported 196 tests, 0 failures, 0 errors, and 53 skipped. The workflow does not provide a PostgreSQL service or test-database credentials, so `TestDatabaseSupport` aborts the four JDBC repository suites when the required configuration is unavailable. The skipped tests are not passing tests. These results were not rerun during the documentation correction.
- The dedicated JDBC test URL is `jdbc:postgresql://localhost:5434/event_management_test`. Do not use the application database for integration tests.
- `EventService.getUpcomingEvents()` sorts by `Event::getStartDateTime`. Comparing `LocalDateTime` includes the calendar date and time, and the console preserves the returned order. Existing sorting tests verify ordering across dates; a direct same-date/different-time test was not identified. This is a coverage limitation, not a missing production feature.
- Option 7 calculates and displays available spots based on accepted invitations. Option 8 filters an event's invitations by `ALL`, `PENDING`, `ACCEPTED`, or `DECLINED`.
- The schema does not enforce unique organizer or participant email addresses. Email uniqueness is not one of the instructor's 11 functional requirements.

---

**Document status:** The original 11 functional requirements remain the source of truth. Implementation status is recorded separately from test coverage; FR-10 has historical local database-backed evidence, while the latest CI run skipped its JDBC suites.