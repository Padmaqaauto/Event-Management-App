# Project Summary - Event Management System

## Overview

This project is a standalone Java console application for a community center. Staff can register participants, organize events, issue invitations, record responses, and review attendance. Data persistence is implemented with PostgreSQL and JDBC.

## Main Capabilities

- Individual and organization-representative participant registration.
- Event create, update, and delete operations with validated date/time range and positive capacity.
- Organizer registration to enable event setup.
- Invitation creation and `PENDING`, `ACCEPTED`, and `DECLINED` status management.
- Duplicate invitation prevention and accepted-attendance capacity enforcement.
- Option 7 displays upcoming events in chronological order with available spots.
- Option 8 displays event invitations and filters them by `ALL`, `PENDING`, `ACCEPTED`, or `DECLINED`.
- Listings for participant events, accepted attendance, and registered participants.

The console menu exposes these operations as options 1–12, with option 0 to exit. See `PROJECT_COMPLETION_REPORT.md` for the per-option behavior and evidence.

## Technology and Architecture

- Java 25 source target and Maven JAR packaging.
- PostgreSQL persistence through JDBC and `PreparedStatement`.
- JUnit 5 model, service, and JDBC integration test suites.
- Layered design: domain models, repository interfaces, JDBC repositories, services, database configuration, and console UI.

The UML domain diagram and DAO/repository, service, and application layer diagrams are in `UML_DOMAIN_MODEL.md`.

## Verification Evidence

- **Historical local verification during available-spots implementation (PR #46; exact local execution date not independently recorded):** `mvn clean verify` reported 196 passed, 0 failures, 0 errors, and 0 skipped against the dedicated isolated PostgreSQL test database.
- **Latest GitHub Actions run #146 (2026-12-04 13:39 UTC, commit `a38eb5b`):** 196 tests reported, 0 failures, 0 errors, and 53 skipped; all skipped tests belong to the four JDBC repository integration suites. The workflow supplies no PostgreSQL test service/configuration, so skipped JDBC tests must not be described as passing.
- The recorded console smoke test displayed the menu and exited using option `0`; it did not test individual menu workflows.

**Readiness:** READY FOR SUBMISSION. All 11 functional requirements are complete, including FR-10. The event-invitations view displays invitation statuses, and available spots are calculated by the service layer.

## Scope Exclusions

Web UI, Spring, Tomcat, WAR packaging, authentication, and authorization are optional enhancements outside the instructor's current assignment.
