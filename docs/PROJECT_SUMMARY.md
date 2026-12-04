# Project Summary - Event Management System

## Overview

This project is a standalone Java console application for a community center. Staff can register participants, organize events, issue invitations, record responses, and review attendance. Data persistence is implemented with PostgreSQL and JDBC.

## Main Capabilities

- Individual and organization-representative participant registration.
- Event create, update, and delete operations with validated date/time range and positive capacity.
- Organizer registration to enable event setup.
- Invitation creation and `PENDING`, `ACCEPTED`, and `DECLINED` status management.
- Filter event invitations by `ALL`, `PENDING`, `ACCEPTED`, or `DECLINED` from console option 8.
- Duplicate invitation prevention and accepted-attendance capacity enforcement.
- Listings for upcoming events, event invitations, participant events, accepted attendance, and registered participants.

The console menu exposes these operations as options 1–12, with option 0 to exit. See `PROJECT_COMPLETION_REPORT.md` for the per-option behavior and evidence.

## Technology and Architecture

- Java 25 source target and Maven JAR packaging.
- PostgreSQL persistence through JDBC and `PreparedStatement`.
- JUnit 5 model, service, and JDBC integration test suites.
- Layered design: domain models, repository interfaces, JDBC repositories, services, database configuration, and console UI.

The UML domain diagram and DAO/repository, service, and application layer diagrams are in `UML_DOMAIN_MODEL.md`.

## Final Review Status

Isolated PostgreSQL verification passed 51 tests across the four JDBC repository integration classes. A full `mvn clean verify` passed 186 tests, with 0 failures, 0 errors, and 0 skipped; test database cleanup was verified. The implementation was merged through PR #42. The latest review separately passed 137 selected model, service, and database-URL safety tests on JDK 27 and an exit-only console smoke run.

**Readiness:** READY FOR SUBMISSION. All 11 functional requirements are complete, including FR-10. The event-invitations view displays invitation statuses, and available spots are calculated by the service layer.

## Scope Exclusions

Web UI, Spring, Tomcat, WAR packaging, authentication, and authorization are optional enhancements outside the instructor's current assignment.
