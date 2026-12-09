# Project Checklist - Event Management System

## 1. Assignment Scope

- [x] Standalone Java console application.
- [x] Java 25 and Maven JAR build.
- [x] PostgreSQL and JDBC persistence.
- [x] JUnit tests.
- [x] Git repository and GitHub Actions.
- [x] Participant and event domain modeling.
- [x] Invitation status and duplicate prevention.
- [x] Capacity validation.
- [x] Browser/Spring/Tomcat content removed from mandatory scope: documentation review complete.

## 2. Domain Model

- [x] Abstract `Participant`.
- [x] `IndividualParticipant`.
- [x] `OrganizationParticipant`.
- [x] `Organizer`.
- [x] `Event`.
- [x] `Invitation`.
- [x] `InvitationStatus`.
- [x] Constructor and field validation.
- [x] UML documentation reviewed against implementation.
- [x] DAO/repository layer class diagram.
- [x] Service layer class diagram.
- [x] Application layer class diagram.

## 3. Database

- [x] PostgreSQL configuration.
- [x] JDBC connection wrapper.
- [x] Organizer table expectations.
- [x] Unified participants table.
- [x] Event table.
- [x] Invitations table.
- [x] PreparedStatement usage.
- [x] Unique invitation pair.
- [x] `schema.sql` statically reviewed for table definitions and constraints.
- [x] Database schema and JDBC persistence verified against the dedicated test database.
- [x] Test-only database endpoint safety guard and run instructions documented.

## 4. Repositories

- [x] `ParticipantRepository` and JDBC implementation.
- [x] `EventRepository` and JDBC implementation.
- [x] `InvitationRepository` and JDBC implementation.
- [x] `OrganizerRepository` and JDBC implementation.
- [x] Create, retrieve, update, and delete operations.
- [x] SQL resource closure with try-with-resources.
- [x] Duplicate invitations rejected by the service and database unique constraint.

## 5. Services and Business Rules

- [x] `ParticipantService`.
- [x] `EventService`.
- [x] `InvitationService`.
- [x] `OrganizerService`.
- [x] Upcoming event filtering and sorting.
- [x] Option 7 displays available event spots in the upcoming-event listing.
- [x] Option 8 filters invitations by ALL, PENDING, ACCEPTED, or DECLINED.
- [ ] Direct same-date/different-time sorting test not identified; chronological sorting is implemented and tested across dates.
- [x] Duplicate invitation check.
- [x] Only accepted invitations counted toward capacity.
- [x] Acceptance capacity transaction and rollback.
- [x] Service capacity check and transactional repository capacity enforcement documented.

## 6. Console Menu

- [x] Main menu and exit.
- [x] Register organizer required for event setup.
- [x] Register participant.
- [x] Create event.
- [x] Update event.
- [x] Delete event.
- [x] Create invitation.
- [x] Update invitation status.
- [x] View upcoming events.
- [x] View event participants/invitations.
- [x] Filter event invitations by ALL, PENDING, ACCEPTED, or DECLINED.
- [x] View participant events.
- [x] View attendance.
- [x] View all participants.

## 7. Tests

- [x] Domain model tests.
- [x] Event/participant/invitation/organizer service tests.
- [x] JDBC repository test classes.
- [x] Transaction and concurrency repository tests.
- [x] Historical local `mvn clean verify` during available-spots implementation (PR #46; exact local run date not independently recorded): 196 passed, 0 failures, 0 errors, 0 skipped against isolated PostgreSQL.
- [x] Latest CI run #146 on 2026-12-04 at commit `a38eb5b`: 196 reported, 0 failures, 0 errors, 53 skipped; all skipped tests are JDBC repository integration tests.
- [x] Console smoke evidence is limited to startup and exit; individual menu workflows are not covered by automated end-to-end testing.

## 8. Documentation

- [x] README aligned to console scope.
- [x] Requirements aligned to instructor assignment.
- [x] Implementation documentation (`docs/IMPLEMENTATION.md`) aligned to assignment scope.
- [x] UML diagram describes actual domain classes.
- [x] UML includes DAO/repository, service, and application layer class diagrams.
- [x] Project summary, completion report, final checklist, and implementation history documented.
- [x] Database design uses actual table names.
- [x] Flowchart is console-only.
- [x] Test plan removes web requirements.
- [x] Documentation checklist removes web/Tomcat/WAR requirements.

## 9. Out of Mandatory Scope

The following must remain future enhancements only:

- Spring or Spring MVC.
- Web/servlet/JSP/Thymeleaf interface.
- Tomcat deployment.
- WAR packaging.
- Authentication and authorization.
- MockMvc.
- Cross-interface integration.
