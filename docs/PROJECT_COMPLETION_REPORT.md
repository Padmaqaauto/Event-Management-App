# Project Completion Report - Event Management System

## 1. Executive Summary

The repository contains an implemented standalone console application for community center event management. The menu routes to participant, organizer, event, invitation, listing, and attendance workflows. The domain, service, repository, and SQL implementations are present and have meaningful unit and integration test classes.

Isolated PostgreSQL verification passed all four JDBC repository integration test classes (51 tests), and a full `mvn clean verify` passed 186 tests with 0 failures, 0 errors, and 0 skipped. Test database cleanup was also verified. This implementation was subsequently merged into `main` through PR #42. FR-10 is **COMPLETE**. The latest documentation review also ran 137 selected model, service, and database-URL safety tests on JDK 27 and an exit-only console smoke test.

## 2. Functional Requirements Traceability

| ID | Requirement | Status | Implementation evidence | Test evidence |
|---|---|---|---|---|
| FR-01 | Register individual participants and organization representatives. | COMPLETE | `ConsoleMenuRunner.registerParticipant()`; `ParticipantService.registerParticipant()`; `JdbcParticipantRepository.save()` maps both concrete participant types. | `ParticipantTest`, `ParticipantServiceTest`; JDBC repository coverage included in the full verification. |
| FR-02 | Create and manage events with title, time range, location, and capacity. | COMPLETE | `ConsoleMenuRunner.createEvent()`, `updateEvent()`, `deleteEvent()`; `Event` validates date range and positive capacity; `EventService`; `JdbcEventRepository`. | `EventTest`, `EventServiceTest`; JDBC repository coverage included in the full verification. |
| FR-03 | Invite a registered participant to an event. | COMPLETE | `ConsoleMenuRunner.createInvitation()`; `InvitationService.createInvitation()`; `JdbcInvitationRepository.save()`. | `InvitationTest`, `InvitationServiceTest`; JDBC repository coverage included in the full verification. |
| FR-04 | Update invitation status to accept or decline. | COMPLETE | `ConsoleMenuRunner.updateInvitationStatus()`; `InvitationService.updateInvitationStatus()`; `JdbcInvitationRepository.update()` performs transactional status updates. | `InvitationServiceTest`; JDBC transaction tests included in the full verification. |
| FR-05 | Prevent duplicate invitations for the same participant/event pair. | COMPLETE | Service duplicate check and schema constraint `uq_invitation_event_participant`. | `InvitationServiceTest`; duplicate insert coverage in `JdbcInvitationRepositoryTest` included in the full verification. |
| FR-06 | Prevent accepted participants exceeding event capacity. | COMPLETE | Service-level accepted count plus transactional event-row lock, capacity check, update, and rollback in `JdbcInvitationRepository.update()`. | `InvitationServiceTest` boundary cases; JDBC rollback/concurrency cases included in the full verification. |
| FR-07 | View all upcoming events. | COMPLETE | Option 7 invokes `EventService.getUpcomingEvents()`, which filters future start times and sorts chronologically. | `EventServiceTest`. |
| FR-08 | View invitations and participants for a selected event. | COMPLETE | Option 8 invokes `ConsoleMenuRunner.displayParticipantsForEvent()` and `InvitationService.getInvitationsByEventId()`. | `InvitationServiceTest`; JDBC repository coverage included in the full verification. |
| FR-09 | View events associated with a selected participant. | COMPLETE | Option 9 invokes `ConsoleMenuRunner.displayEventsForParticipant()` and retrieves invitations by participant ID. | `InvitationServiceTest`; JDBC repository coverage included in the full verification. |
| FR-10 | Store and retrieve data using SQL and JDBC. | COMPLETE | JDBC repositories and `src/main/resources/schema.sql` implement persistence, generated identifiers, constraints, and relationships. | Isolated PostgreSQL verification: four JDBC repository integration test classes, 51 passed. Full `mvn clean verify`: 186 passed, 0 failures, 0 errors, 0 skipped; test database cleanup verified. The implementation was merged through PR #42. |
| FR-11 | Interact through a menu-driven console interface. | COMPLETE | `ConsoleMenu.display()` lists options 0–12; `ConsoleMenuRunner.run()` dispatches them; `EventManagementApplication.main()` starts the console application. | Exit-only smoke run displayed the menu and exited normally. |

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

An exit-only run was executed using `mvn exec:java` with input `0`. It displayed the actual 0–12 menu and the normal goodbye output. No database-backed operation was attempted during this smoke run.

Console output captured from that run:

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
- `EventService.getUpcomingEvents()` uses a stream and lambda to filter future events and sorts by `startDateTime`.
- `EventService.getEventsSortedByStartDate()` sorts all events by start date/time.
- `InvitationService.createInvitation()` searches a participant's event invitations with `stream().anyMatch(...)`.
- `InvitationService.updateInvitationStatus()` and `getAvailableSpots()` count accepted invitations with stream filters.
- `InvitationService.getAvailableSpots()` calculates remaining capacity and is covered by `InvitationServiceTest`.
- Console option 10 filters attendance to accepted invitations.
- Option 8 filters invitations by `ALL`, `PENDING`, `ACCEPTED`, or `DECLINED`; option 10 filters accepted attendance.

## 6. PostgreSQL and JDBC

`schema.sql` defines `organizer`, `event`, `participants`, and `invitations`. It contains primary keys, foreign keys, positive-capacity and valid-time checks, participant type/detail checks, supported invitation status checks, and a unique `(event_id, participant_id)` constraint. Deleting an event or participant cascades to its invitations; deleting an organizer is restricted while an event references it.

JDBC repositories use parameterized `PreparedStatement`s, generated IDs via PostgreSQL `RETURNING`, and try-with-resources. Invitation status acceptance uses an explicit transaction, event row lock, capacity check, commit, and rollback.

Isolated PostgreSQL integration testing verified repository behavior and database cleanup.

Integration tests are guarded to allow only `jdbc:postgresql://localhost:5434/event_management_test` (or its documented loopback equivalent). No database password is included in this report.

## 7. Test and Console Evidence

### Isolated PostgreSQL and full Maven verification

- Four JDBC repository integration test classes: **51 tests passed**.
- Full `mvn clean verify`: **186 tests passed, 0 failures, 0 errors, 0 skipped**.
- Test database cleanup was verified.
- The implementation was subsequently merged into `main` through PR #42.

### Additional review checks

- Model/service/DB URL guard selection: **137 tests passed, 0 failures, 0 errors, 0 skipped**, using the available JDK 27 runtime. This is a separate, targeted run and not a rerun of the full suite.
- Console smoke run: startup displayed options 0–12; input `0` exited normally.

The successful automated verification includes JDBC persistence tests; the console smoke test confirms menu startup and exit.

## 8. UML, Documentation, and Git

- `docs/UML_DOMAIN_MODEL.md` contains the domain model and DAO/repository, service, and application layer class diagrams.
- `docs/APP_FLOWCHART.md` records console workflows.
- Git history shows feature branches merged into `main`, including the isolated PostgreSQL implementation through PR #42 and organizer registration in merge commit `cf54e97` (PR #43).
- GitHub Actions configures JDK 25 and runs `mvn clean verify`.

## 9. Final Readiness

**READY FOR SUBMISSION.** All 11 functional requirements are COMPLETE, including FR-10, supported by successful isolated PostgreSQL integration and full Maven verification. No implementation changes were made as part of this documentation review.
