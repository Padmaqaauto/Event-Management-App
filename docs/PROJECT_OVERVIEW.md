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

Isolated PostgreSQL verification passed 51 JDBC repository tests, and a full `mvn clean verify` passed 186 tests with no failures, errors, or skips; test database cleanup was verified. The latest review separately passed 137 selected tests on JDK 27. The event-invitations view displays invitation statuses, and the attendance list filters accepted invitations.

## 6. Out of Mandatory Scope

The following are optional future enhancements, not assignment requirements:

- Web dashboard or pages
- Spring/Spring MVC or Jakarta Servlets
- Thymeleaf or JSP
- Tomcat or WAR deployment
- Authentication and authorization

## 7. Learning Outcomes

The project demonstrates encapsulation, inheritance, polymorphism, interfaces, collections, streams, lambda expressions, JDBC, transactions, exception handling, Maven, JUnit, and Git.
