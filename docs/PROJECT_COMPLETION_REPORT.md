# Project Completion Report - Event Management System

## 1. Executive Summary

The repository contains an implemented standalone console application for community center event management. Its menu routes to participant, organizer, event, invitation, listing, and attendance operations. The source includes domain, service, repository, and SQL layers. Automated model/service tests and JDBC repository integration suites exist; three empty test classes (`EventManagementApplicationTest`, `GlobalExceptionHandlerTest`, and `ConsoleMenuTest`) contain no test methods.

**Historical local verification during available-spots implementation (PR #46; exact local execution date not independently recorded):** `mvn clean verify` reported 196 passed, 0 failures, 0 errors, and 0 skipped against the dedicated isolated PostgreSQL test database. **Latest GitHub Actions run #146 (2026-12-04 13:39 UTC, commit `a38eb5b`):** 196 tests reported, 0 failures, 0 errors, and 53 skipped. All skipped tests belong to the four JDBC repository integration suites; CI did not provide a PostgreSQL test service or test-database credentials. The build and JAR upload succeeded, but skipped JDBC tests are not passing tests. FR-10 implementation is **COMPLETE**; its latest CI integration-test execution is skipped.

## 2. Functional Requirements Traceability

| ID | Requirement | Status | Implementation evidence | Test evidence |
|---|---|---|---|---|
| FR-01 | Register individual participants and organization representatives. | COMPLETE | `ConsoleMenuRunner.registerParticipant()`; `ParticipantService.registerParticipant()`; `JdbcParticipantRepository.save()` maps both concrete participant types. | `ParticipantTest` and `ParticipantServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-02 | Create and manage events with title, time range, location, and capacity. | COMPLETE | `ConsoleMenuRunner.createEvent()`, `updateEvent()`, `deleteEvent()`; `Event` validates date range and positive capacity; `EventService`; `JdbcEventRepository`. | `EventTest` and `EventServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-03 | Invite a registered participant to an event. | COMPLETE | `ConsoleMenuRunner.createInvitation()`; `InvitationService.createInvitation()`; `JdbcInvitationRepository.save()`. | `InvitationTest` and `InvitationServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-04 | Update invitation status to accept or decline. | COMPLETE | `ConsoleMenuRunner.updateInvitationStatus()`; `InvitationService.updateInvitationStatus()`; `JdbcInvitationRepository.update()` performs transactional status updates. | `InvitationServiceTest`; JDBC transaction coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-05 | Prevent duplicate invitations for the same participant/event pair. | COMPLETE | Service duplicate check and schema constraint `uq_invitation_event_participant`. | `InvitationServiceTest`; JDBC duplicate-insert coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-06 | Prevent accepted participants exceeding event capacity. | COMPLETE | Service-level accepted count plus transactional event-row lock, capacity check, update, and rollback in `JdbcInvitationRepository.update()`. | `InvitationServiceTest` boundary cases; JDBC rollback/concurrency coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-07 | View all upcoming events. | COMPLETE | Option 7 invokes `EventService.getUpcomingEvents()`, which filters future start times and sorts by `Event::getStartDateTime`; it displays available spots using `InvitationService.getAvailableSpots(Event)`. | `EventServiceTest` verifies chronological ordering across dates; `InvitationServiceTest` covers available spots. A direct same-date/different-time sorting test was not identified. |
| FR-08 | View invitations and participants for a selected event. | COMPLETE | Option 8 invokes `ConsoleMenuRunner.displayParticipantsForEvent()` and offers `ALL`, `PENDING`, `ACCEPTED`, and `DECLINED` filters through `InvitationService.filterInvitationsByStatus(List<Invitation>, InvitationStatus)`. | `InvitationServiceTest` covers the status filters; `JdbcInvitationRepositoryTest` lookup was exercised in historical local verification and skipped in CI run #146. |
| FR-09 | View events associated with a selected participant. | COMPLETE | Option 9 invokes `ConsoleMenuRunner.displayEventsForParticipant()` and retrieves invitations by participant ID. | `InvitationServiceTest`; JDBC repository coverage was exercised in historical local verification and skipped in CI run #146. |
| FR-10 | Store and retrieve data using SQL and JDBC. | COMPLETE | JDBC repositories and `src/main/resources/schema.sql` implement persistence, generated identifiers, constraints, and relationships. | Historical local `mvn clean verify` during available-spots implementation (PR #46; exact local run date not independently recorded): 196 passed, 0 failures, 0 errors, 0 skipped against isolated PostgreSQL. Latest CI run #146: 196 reported, 0 failures, 0 errors, 53 skipped; all skipped tests are from the JDBC suites. |
| FR-11 | Interact through a menu-driven console interface. | COMPLETE | `ConsoleMenu.display()` lists options 0–12; `ConsoleMenuRunner.run()` dispatches them; `EventManagementApplication.main()` starts the console application. | Exit-only smoke run displayed the menu and exited normally. Individual menu workflows were not verified end-to-end. |

## 3. Console Menu Operations

`ConsoleMenuRunner.run()` maps the menu selections to the methods below. `ConsoleApplication` creates the JDBC repositories and services and injects those services into the runner.

| Option | Menu operation | Console workflow and service path |
|---:|---|---|
| 1 | Register Participant | `registerParticipant()` creates either an `IndividualParticipant` or `OrganizationParticipant` and calls `ParticipantService.registerParticipant()`. |
| 2 | Create Event | `createEvent()` collects event data, resolves an organizer, constructs a validated `Event`, and calls `EventService.createEvent()`. |
| 3 | Update Event | `updateEvent()` loads the selected event, collects replacement values, and calls `EventService.updateEvent()`. |
| 4 | Delete Event | `deleteEvent()` confirms the requested deletion and calls `EventService.deleteEvent()`. |
| 5 | Invite Participant to Event | `createInvitation()` resolves the event and participant and calls `InvitationService.createInvitation()`, which rejects duplicates. |
| 6 | Update Invitation Status | `updateInvitationStatus()` reads an invitation ID and supported status, then calls `InvitationService.updateInvitationStatus()`. |
| 7 | View Upcoming Events | `displayUpcomingEvents()` calls `EventService.getUpcomingEvents()` and displays the chronologically sorted future events with available spots from `InvitationService.getAvailableSpots(event)`. |
| 8 | View Participants and Invitations for an Event | `displayParticipantsForEvent()` retrieves invitations once, offers `ALL`, `PENDING`, `ACCEPTED`, and `DECLINED` filters through `InvitationService.filterInvitationsByStatus()`, and displays matching participant information and invitation status. |
| 9 | View Events for a Participant | `displayEventsForParticipant()` retrieves invitations for the participant and displays the associated events. |
| 10 | View Attendance List | `displayAttendanceList()` selects accepted invitations for an event and displays the attendee list. |
| 11 | View All Participants | `displayAllParticipants()` calls `ParticipantService.getAllParticipants()` and displays each participant type and details. |
| 12 | Register Organizer | `registerOrganizer()` calls `OrganizerService.registerOrganizer()`; the returned ID can be used when creating events. |
| 0 | Exit | The runner prints its exit message and stops the menu loop. |

An exit-only run was executed using `mvn exec:java` with input `0`. It displayed the actual 0–12 menu and the normal goodbye output. No database-backed operation was attempted; this is startup-and-exit evidence only, not menu-by-menu end-to-end verification.

Recorded exit-only smoke transcript:

```text
=== Event Management System ===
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
Select an option:
Thank you for using Event Management System.
Goodbye!
```

## 4. Domain Model and Object-Oriented Design

- `Participant` is abstract; `IndividualParticipant` and `OrganizationParticipant` provide polymorphic participant types and display names.
- `Event` refers to its responsible `Organizer`.
- `Invitation` refers to an `Event` and a `Participant`, and uses the `InvitationStatus` enum.
- Model state is generally private and accessed through methods. Constructors validate key domain invariants, including event date order/capacity and participant details.
- Services own application operations and rules; repository interfaces abstract persistence; JDBC repositories perform SQL and row mapping; console classes handle user input/output.

## 5. Collections and Functional Programming

- Collections are used for repository and service result sets (`List`).
- `EventService.getUpcomingEvents()` uses a stream and lambda to filter future events and sorts by `Event::getStartDateTime`. `LocalDateTime` comparison includes calendar date and time, and the console preserves the returned order.
- `EventService.getEventsSortedByStartDate()` sorts all events by start date/time.
- `InvitationService.createInvitation()` searches a participant's event invitations with `stream().anyMatch(...)`.
- `InvitationService.updateInvitationStatus()` and `getAvailableSpots()` count accepted invitations with stream filters.
- `InvitationService.getAvailableSpots()` calculates remaining capacity and is covered by `InvitationServiceTest`.
- `EventServiceTest` verifies chronological ordering across different dates; a direct test of events on the same date with different times was not identified. This is a test-coverage gap, not a missing production sort.
- Console option 7 displays upcoming events with available spots. Option 8 filters invitations by `ALL`, `PENDING`, `ACCEPTED`, or `DECLINED`; option 10 filters accepted attendance.

## 6. PostgreSQL and JDBC

`schema.sql` defines `organizer`, `event`, `participants`, and `invitations`. It contains primary keys, foreign keys, positive-capacity and valid-time checks, participant type/detail checks, supported invitation status checks, and a unique `(event_id, participant_id)` constraint. Deleting an event or participant cascades to its invitations; deleting an organizer is restricted while an event references it.

JDBC repositories use parameterized `PreparedStatement`s, generated IDs via PostgreSQL `RETURNING`, and try-with-resources. Invitation status acceptance uses an explicit transaction, event row lock, capacity check, commit, and rollback.

Isolated PostgreSQL integration testing verified repository behavior and database cleanup.

Integration tests are guarded to allow only `jdbc:postgresql://localhost:5434/event_management_test` (or its documented loopback equivalent). No database password is included in this report.

## 7. Test and Console Evidence

| Verification | Result | Meaning |
|---|---|---|
| Historical local database-backed verification during available-spots implementation (PR #46; exact local execution date not independently recorded) | `mvn clean verify`: 196 passed, 0 failures, 0 errors, 0 skipped | Full local verification using the dedicated isolated PostgreSQL test database. This was not rerun during the documentation correction. |
| Latest GitHub Actions run #146 (2026-12-04 13:39 UTC; commit `a38eb5b`) | 196 reported, 0 failures, 0 errors, 53 skipped | CI build succeeded. All 53 skipped tests are in the four JDBC repository integration suites; the workflow supplies no PostgreSQL test service/configuration. Skipped tests are not passed tests. |
| Documented console smoke run | Startup/menu display followed by input `0` and normal exit | Confirms startup and exit only. It did not exercise individual menu operations or access the database. |

A separate targeted model/service/database-URL safety run was recorded on December 4, 2026 using JDK 27 (137 passed, 0 failures, 0 errors, 0 skipped); it was not a full Java 25 verification. Individual console menu workflows have not been verified end-to-end. The empty test classes `EventManagementApplicationTest`, `GlobalExceptionHandlerTest`, and `ConsoleMenuTest` contain no automated tests.

## 8. UML, Documentation, and Git

- `docs/UML_DOMAIN_MODEL.md` contains the domain model and DAO/repository, service, and application layer class diagrams.
- `docs/APP_FLOWCHART.md` records console workflows.
- PRs #44, #45, and #46 are merged into `main`; current `origin/main` is `a38eb5b`.
- GitHub Actions configures JDK 25 and runs `mvn clean verify`, but does not configure a PostgreSQL test service or database credentials. Run #146 consequently skipped its JDBC repository tests.

## 9. Final Readiness

**READY FOR SUBMISSION.** The 11 original functional requirements have implementation evidence, including SQL/JDBC persistence. Historical local isolated-PostgreSQL verification passed; the latest CI skipped its JDBC suites because the workflow lacks their required database configuration. Console execution evidence remains limited to startup and exit, and same-date/different-time ordering lacks a direct test. No application implementation changes were made as part of this documentation correction.
