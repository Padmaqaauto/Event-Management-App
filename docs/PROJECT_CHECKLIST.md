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
- [x] `schema.sql` corrected into an executable, tested script.
- [ ] Database constraints aligned and verified with live PostgreSQL.
- [ ] Test-only database setup documented and automated.

## 4. Repositories

- [x] `ParticipantRepository` and JDBC implementation.
- [x] `EventRepository` and JDBC implementation.
- [x] `InvitationRepository` and JDBC implementation.
- [x] `OrganizerRepository` and JDBC implementation.
- [x] Create, retrieve, update, and delete operations.
- [x] SQL resource closure with try-with-resources.
- [ ] Domain-specific duplicate invitation error from repository save.

## 5. Services and Business Rules

- [x] `ParticipantService`.
- [x] `EventService`.
- [x] `InvitationService`.
- [x] `OrganizerService`.
- [x] Upcoming event filtering and sorting.
- [x] Duplicate invitation check.
- [x] Only accepted invitations counted toward capacity.
- [x] Acceptance capacity transaction and rollback.
- [ ] Unify service and repository capacity checks where appropriate.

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
- [x] View participant events.
- [x] View attendance.
- [x] View all participants.
- [ ] Console workflow tests.
- [ ] Invalid input and database/application exception workflow tests.

## 7. Tests

- [x] Domain model tests.
- [x] Event/participant/invitation/organizer service tests.
- [x] JDBC repository test classes.
- [x] Transaction and concurrency repository tests.
- [ ] Fill empty `ConsoleMenuTest`.
- [ ] Fill empty application/exception test classes.
- [ ] Execute tests with Java 25.
- [ ] Execute integration tests against an isolated PostgreSQL test database.
- [ ] Record actual test results.

## 8. Documentation

- [x] README aligned to console scope.
- [x] Requirements aligned to instructor assignment.
- [x] Implementation plan scope corrected.
- [x] UML diagram describes actual domain classes.
- [x] UML includes DAO/repository, service, and application layer class diagrams.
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
