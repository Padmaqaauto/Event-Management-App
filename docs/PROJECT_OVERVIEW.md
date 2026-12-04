# Project Overview - Event Management System

## 1. Purpose

The Event Management System is a standalone Java console application for community center staff. It manages events, individuals, representatives of companies or organizations, invitations, and attendance.

The mandatory scope is defined by the instructor's assignment. The application is not required to provide a browser interface or deployment beyond a standard Maven JAR.

## 2. Problem

A community center needs to:

- Keep participant and event information in one place.
- Prevent duplicate invitations.
- Prevent attendance from exceeding event capacity.
- Find upcoming events.
- Identify participants invited to an event.
- Identify events to which a participant was invited.
- Review the accepted participant list.

## 3. Scope

### Implemented Core

- Individual participant registration.
- Organization participant/representative registration.
- Event creation, update, deletion, retrieval, and upcoming-event listing.
- Invitation creation and status updates.
- Duplicate invitation prevention.
- Accepted invitation capacity validation.
- Transactional JDBC status updates.
- Participant, event, and invitation listings.
- Attendance display for accepted participants.
- PostgreSQL persistence through JDBC.
- A numbered console menu.
- Organizer registration to support event setup.
- Option 7 displays upcoming events sorted by `Event::getStartDateTime`, including available spots calculated from accepted invitations.
- Option 8 filters event invitations by `ALL`, `PENDING`, `ACCEPTED`, or `DECLINED`.

### Participant Modeling

The implementation uses an abstract `Participant` class with:

- `IndividualParticipant`
- `OrganizationParticipant`

`OrganizationParticipant` stores the organization name and contact person directly in the unified participant record. It does not represent a separate organization registration or organization CRUD module.

## 4. Architecture

```text
Console Menu
     |
     v
Services
     |
     v
Repository Interfaces
     |
     v
JDBC Implementations
     |
     v
PostgreSQL
```

Responsibilities:

| Layer | Responsibility |
|---|---|
| Model | Domain entities and validation |
| Service | Business rules and application operations |
| Repository | Persistence contracts |
| JDBC Repository | SQL and result mapping |
| Database | Connection configuration |
| Console UI | Menu input and output |

## 5. Technology

- Java 25
- Maven JAR packaging
- PostgreSQL
- JDBC
- JUnit 5
- Git and GitHub Actions

JUnit tests use fake repository implementations for some service tests and PostgreSQL integration tests for JDBC repository behavior. Mockito is not currently listed in `pom.xml`.

Upcoming events are ordered by `LocalDateTime`, which compares both calendar date and time; the console displays the order returned by `EventService`. Existing sorting tests verify order across different dates. A direct same-date/different-time sorting test was not identified, which is a test-coverage gap rather than a missing sorting implementation.

**Historical local verification during available-spots implementation (PR #46; exact local execution date not independently recorded):** `mvn clean verify` reported 196 passed, 0 failures, 0 errors, and 0 skipped against the isolated PostgreSQL test database. **Latest GitHub Actions run #146 (2026-12-04 13:39 UTC, commit `a38eb5b`):** 196 tests reported, 0 failures, 0 errors, and 53 skipped; the skipped tests are all from the four JDBC repository integration suites because the workflow does not provide a PostgreSQL test service/configuration.

## 6. Out of Mandatory Scope

The following are optional future enhancements, not assignment requirements:

- Web dashboard or pages
- Spring/Spring MVC or Jakarta Servlets
- Thymeleaf or JSP
- Tomcat or WAR deployment
- Authentication and authorization

## 7. Learning Outcomes

The project demonstrates encapsulation, inheritance, polymorphism, interfaces, collections, streams, lambda expressions, JDBC, transactions, exception handling, Maven, JUnit, and Git.
