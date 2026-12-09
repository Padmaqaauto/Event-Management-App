# Implementation History - Event Management System

> This file preserves the project's phase-by-phase implementation notes. The final implementation state and closure assessment are summarized in `PROJECT_COMPLETION_REPORT.md` and `FINAL_SUBMISSION_CHECKLIST.md`.

## 1. Purpose

This document describes the development phases, implementation progress, and verification activities for the Event Management System.

The project is a Java-based, console-driven application for managing community center events, participants, invitations, and attendance.

The application uses:

- Java 25
- Maven
- PostgreSQL
- JDBC
- JUnit 5
- Git and GitHub

Implementation is carried out incrementally. Each major feature is developed, tested, committed, and merged before proceeding to the next feature.

> **Project scope:** The mandatory assignment is a standalone console application. A browser-based interface is not part of the instructor's requirements.

---

# Development Phases and Progress

## Phase 1 - Requirements and Design

**Date:** November 26, 2026

**Objective:** Understand the project scenario and establish the initial application design.

### Tasks

- [x] Review the project scenario.
- [x] Identify the community center event-management needs.
- [x] Identify participants, events, invitations, and organizers.
- [x] Define the initial application architecture.
- [x] Review the application flowchart.
- [x] Review the UML domain model.
- [x] Document DAO/repository, service, and application layer class diagrams.
- [x] Review the database design.
- [x] Confirm the main business rules.
- [x] Confirm that the console application is the mandatory delivery scope.
- [x] Add and align the project documentation.

### Deliverables

- Project overview
- Requirements
- Application flowchart
- UML domain model, including DAO/repository, service, and application layer class diagrams
- Database design

---

## Phase 2 - GitHub and Maven Setup

**Date:** November 26, 2026

**Objective:** Create the project repository and establish the build configuration.

### Tasks

- [x] Create the GitHub repository.
- [x] Add `README.md`.
- [x] Add planning and requirements documentation.
- [x] Add `.gitignore`.
- [x] Create the Maven project.
- [x] Configure Java compiler release 25.
- [x] Configure standard JAR packaging.
- [x] Add JUnit 5 dependencies.
- [x] Create the initial package structure.
- [x] Add the GitHub Actions Maven workflow.
- [x] Prepare the project for incremental feature development.

### Deliverables

- GitHub repository
- Maven `pom.xml`
- Java package structure
- GitHub Actions workflow

---

## Phase 3 - Database, Application Foundation, and Event Management

**Date:** November 27, 2026

**Objective:** Establish database connectivity and implement the first business feature.

### Tasks

- [x] Implement the standalone console entry point.
- [x] Configure PostgreSQL database connection settings.
- [x] Implement `DatabaseConfig`.
- [x] Implement `DatabaseConnection`.
- [x] Verify JDBC connectivity.
- [x] Create the initial database table design.
- [x] Implement the `Event` domain model.
- [x] Add event constructor validation.
- [x] Define `EventRepository`.
- [x] Implement `JdbcEventRepository`.
- [x] Implement basic `EventService` operations.

### Deliverables

- Database connectivity
- Event model and validation
- Event repository and JDBC implementation
- Event creation and retrieval functionality

---

## Phase 4 - Event Management Completion and Testing

**Date:** November 30, 2026

**Objective:** Complete event management and test the feature.

### Tasks

- [x] Implement event update functionality.
- [x] Implement event deletion functionality.
- [x] Implement upcoming event retrieval.
- [x] Sort upcoming events by start date and time.
- [x] Filter events using Streams and Lambda expressions.
- [x] Create `EventTest`.
- [x] Create `EventServiceTest`.
- [x] Create `JdbcEventRepositoryTest`.
- [x] Add event-related application exceptions.
- [x] Verify event persistence operations.

### Deliverables

- Complete Event Management module
- Event unit and service tests
- Event repository integration tests

---

## Phase 5 - Participant Management

**Date:** December 1, 2026

**Objective:** Implement participant registration and object-oriented relationships.

### Tasks

- [x] Implement abstract `Participant`.
- [x] Implement `IndividualParticipant`.
- [x] Implement `OrganizationParticipant`.
- [x] Demonstrate inheritance and polymorphism.
- [x] Create the unified `participants` database table.
- [x] Define `ParticipantRepository`.
- [x] Implement `JdbcParticipantRepository`.
- [x] Implement `ParticipantService`.
- [x] Add participant validation.
- [x] Create JUnit tests for participant registration and retrieval.

### Deliverables

- Individual participant support
- Organization participant/representative support
- Participant repository and service
- Participant domain and integration tests

---

## Phase 6 - Invitation Management

**Date:** December 2, 2026

**Objective:** Connect participants with events through invitations.

### Tasks

- [x] Implement `Invitation`.
- [x] Implement `InvitationStatus`.
- [x] Add `PENDING`, `ACCEPTED`, and `DECLINED` statuses.
- [x] Create the `invitations` database table.
- [x] Establish event-participant relationships.
- [x] Define `InvitationRepository`.
- [x] Implement `JdbcInvitationRepository`.
- [x] Implement `InvitationService`.
- [x] Prevent duplicate invitations.
- [x] Add `DuplicateInvitationException`.
- [x] Write JUnit tests for invitation creation.

### Deliverables

- Invitation domain model
- Invitation repository and service
- Duplicate invitation prevention
- Invitation creation tests

---

## Phase 7 - Invitation Status and Capacity Management

**Date:** December 3, 2026

**Objective:** Implement invitation responses and enforce event capacity rules.

### Tasks

- [x] Implement invitation acceptance.
- [x] Implement invitation decline.
- [x] Validate invitation statuses.
- [x] Calculate the accepted participant count.
- [x] Implement available-place calculation.
- [x] Prevent event overbooking.
- [x] Add `EventCapacityExceededException`.
- [x] Implement transactional database operations.
- [x] Add transaction rollback coverage.
- [x] Add concurrent invitation acceptance coverage.
- [x] Write invitation status unit tests.
- [x] Test capacity boundary scenarios.

### Organizer Support

- [x] Fix Organizer constructor validation and email assignment.
- [x] Create `OrganizerRepository`.
- [x] Implement `JdbcOrganizerRepository`.
- [x] Implement `OrganizerService`.
- [x] Add organizer service tests.
- [x] Add organizer repository integration tests.

### Deliverables

- Complete invitation status workflow
- Capacity validation
- Transactional JDBC acceptance
- Organizer support

---

## Phase 8 - Console Application Integration

**Date:** December 4, 2026

**Objective:** Integrate the completed services into the standalone console application.

### Console Integration

- [x] Implement `ConsoleMenu`.
- [x] Implement `ConsoleMenuRunner`.
- [x] Integrate `EventService`.
- [x] Integrate `OrganizerService`.
- [x] Integrate `ParticipantService`.
- [x] Integrate `InvitationService`.
- [x] Implement recoverable console exception handling.

### Implemented Menu Operations

- [x] Register participant.
- [x] Register organizer for event setup.
- [x] Create event.
- [x] Update event.
- [x] Delete event.
- [x] Invite participant to event.
- [x] Update invitation status.
- [x] View upcoming events.
- [x] View participants and invitations for an event.
- [x] View events for a participant.
- [x] View attendance.
- [x] View all participants.
- [x] Exit normally.

### Verification

- [x] Run an exit-only console smoke test: startup displayed the menu and input `0` exited normally.
- [x] Run automated model and service unit tests separately from the console smoke test.
- [x] Run JDBC repository integration tests historically against the dedicated isolated PostgreSQL test database.
- [x] Review Git commits and documentation.

Individual console menu workflows were not verified end-to-end. The exit-only smoke test did not select a database-backed menu operation.

### Deliverables

- Working console application
- Integrated service and repository layers
- Menu-driven event and participant workflows
- JDBC/PostgreSQL persistence

---

# Testing Strategy

| Testing Level | Framework / Approach |
|---|---|
| Domain model testing | JUnit 5 |
| Service unit testing | JUnit 5 with fake repository implementations |
| Repository testing | JUnit 5 and PostgreSQL |
| Transaction testing | JDBC integration tests |
| Console execution check | Exit-only smoke test; no automated menu-by-menu end-to-end suite |
| Build verification | Maven |

## Current Test Coverage

| Test Area | Test Class(es) and verified examples |
|---|---|
| Domain models | `EventTest`, `ParticipantTest`, `InvitationTest` |
| Event service | `EventServiceTest`; `getUpcomingEventsShouldReturnEventsInChronologicalOrder()` and `getEventsSortedByStartDateShouldReturnChronologicalOrder()` cover ordering across different dates. A direct same-date/different-time case was not identified. |
| Participant and organizer services | `ParticipantServiceTest`, `OrganizerServiceTest` |
| Invitation service | `InvitationServiceTest`; status-filter tests include `filterInvitationsByStatusShouldReturnPendingInvitations()`, `filterInvitationsByStatusShouldReturnAcceptedInvitations()`, and `filterInvitationsByStatusShouldReturnDeclinedInvitations()`. Available-spot cases include `getAvailableSpotsShouldCountOnlyAcceptedInvitations()` and `getAvailableSpotsShouldReturnZeroWhenEventIsFull()`. |
| JDBC repositories | `JdbcEventRepositoryTest`, `JdbcInvitationRepositoryTest`, `JdbcOrganizerRepositoryTest`, `JdbcParticipantRepositoryTest` |
| Test database URL guard | `TestDatabaseSupportTest` |
| Retained web scaffold (outside console assignment scope) | `EventControllerTest`, `HomeControllerTest`, `InvitationControllerTest`, `ParticipantControllerTest` |

`EventManagementApplicationTest`, `GlobalExceptionHandlerTest`, and `ConsoleMenuTest` currently contain only empty test classes and no test methods. They provide no application-startup, exception-handler, or console-menu test coverage.

The repository integration tests insert and delete their own database fixtures. They must run only against the dedicated isolated test database described in `TEST_PLAN.md`.

---

# Build and Run

## Prerequisites

- JDK 25
- Maven
- PostgreSQL
- Database credentials supplied through environment variables or local configuration

## Maven Build

```powershell
mvn clean verify
```

## Console Run

```powershell
mvn exec:java
```

Record Maven test outcomes with the actual execution evidence; do not infer a successful run from the configured Java target alone.

---

# Current Implementation Status

The main domain, repository, service, database, and console layers are implemented. The following are distinct historical and CI results; these tests were not rerun as part of this documentation correction:

- **Historical local verification during the available-spots implementation (PR #46; local execution date not independently recorded):** `mvn clean verify` reported 196 passed, 0 failures, 0 errors, and 0 skipped against the dedicated isolated PostgreSQL test database.
- **Latest GitHub Actions run #146 (2026-12-04 13:39 UTC), commit `a38eb5b`:** 196 tests reported, 0 failures, 0 errors, and 53 skipped. All 53 skipped tests belong to the four JDBC repository integration suites. The workflow does not provide a PostgreSQL service or test-database credentials; `TestDatabaseSupport` aborts those integration tests when its required configuration is unavailable. The CI build and JAR upload succeeded; skipped tests are not passing tests.
- **Console execution:** the documented smoke run verifies startup, menu display, and exit only. It does not verify individual menu workflows.

---

# Optional Future Work

The following items are outside the instructor's mandatory scope:

- Browser application
- Spring or Spring MVC
- Jakarta Servlets or JSP
- Thymeleaf
- Tomcat deployment
- WAR packaging
- MockMvc testing
- Authentication and authorization
