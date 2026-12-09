# Project Documentation Checklist - Event Management System

## 1. Core Documents

- [x] `README.md`
- [x] `docs/PROJECT_OVERVIEW.md`
- [x] `docs/REQUIREMENTS.md`
- [x] `docs/APP_FLOWCHART.md`
- [x] `docs/UML_DOMAIN_MODEL.md`
- [x] `docs/DATABASE_DESIGN.md`
- [x] `docs/IMPLEMENTATION.md`
- [x] `docs/PROJECT_CHECKLIST.md`
- [x] `docs/TEST_PLAN.md`
- [x] `docs/PROJECT_SUMMARY.md`
- [x] `docs/PROJECT_COMPLETION_REPORT.md`
- [x] `docs/FINAL_SUBMISSION_CHECKLIST.md`

## 2. Scope

- [x] Console application is the mandatory application interface.
- [x] Web interface is not described as mandatory.
- [x] Spring/Spring MVC is not described as mandatory.
- [x] Tomcat and WAR deployment are not described as mandatory.
- [x] MockMvc and web controller testing are not described as mandatory.
- [x] Authentication and authorization are out of mandatory scope.
- [x] Any future web work is clearly optional.

## 3. Project Setup

- [x] Java 25 documented.
- [x] Maven JAR packaging documented.
- [x] PostgreSQL/JDBC documented.
- [x] Database environment variables documented.
- [x] Maven build command documented.
- [x] Console run command documented.
- [x] Maven `clean verify` command documented.
- [x] Historical local verification (196 passed, 0 failures, 0 errors, 0 skipped against isolated PostgreSQL) is distinguished from CI.
- [x] Latest CI run #146 is reported as 196 tests, 0 failures, 0 errors, 53 skipped; skipped JDBC tests are not described as passing.

## 4. Database

- [x] Database name documented.
- [x] Actual table names documented.
- [x] Unified participant table documented.
- [x] Invitations and foreign keys documented.
- [x] Unique invitation pair documented.
- [x] SQL file status documented.
- [x] SQL file and constraints reviewed statically.
- [x] Earlier application and verification of `schema.sql` against dedicated PostgreSQL test database recorded.
- [ ] Database credentials remain outside source control.

## 5. Architecture

- [x] Model responsibility documented.
- [x] Service responsibility documented.
- [x] Repository responsibility documented.
- [x] JDBC implementation responsibility documented.
- [x] Console responsibility documented.
- [x] Shared web architecture removed.
- [x] Actual package structure reflected.

## 6. Console

- [x] Entry point documented.
- [x] Main menu options documented.
- [x] Participant registration documented.
- [x] Organizer registration documented as event setup functionality.
- [x] Event operations documented.
- [x] Invitation operations documented.
- [x] Attendance operations documented.
- [x] Exit-only console smoke output recorded; it verifies startup and exit only, not individual menu workflows.
- [x] Option 7 available-spots display documented.
- [x] Option 8 invitation status filtering documented.

## 7. UML and Domain Modeling

- [x] `Participant` inheritance documented.
- [x] `IndividualParticipant` documented.
- [x] `OrganizationParticipant` documented.
- [x] No separate organization entity invented.
- [x] Event and organizer relationship documented.
- [x] Event/invitation/participant relationships documented.
- [x] `InvitationStatus` enum documented.
- [x] DAO/repository layer class diagram included.
- [x] Service layer class diagram included.
- [x] Application layer class diagram included.

## 8. Testing

- [x] JUnit 5 documented.
- [x] Unit test areas documented.
- [x] Repository integration tests documented.
- [x] Transaction/concurrency tests documented.
- [x] Event sorting coverage limitation documented: across-date order is tested; no direct same-date/different-time test was identified.
- [x] Dedicated test database endpoint documented.
- [x] Historical local JDBC-backed verification and latest CI skipped-test result are clearly distinguished.

## 9. Git and CI

- [x] Git and feature-branch workflow documented.
- [x] GitHub Actions Maven workflow retained.
- [x] Workflow is confirmed to set up JDK 25 and run Maven `clean verify`.
- [x] Workflow artifact upload uses `target/*.jar`.
- [x] Workflow does not supply a PostgreSQL service/test database configuration; the four JDBC suites are skipped by `TestDatabaseSupport` when required configuration is unavailable.

## 10. Final Review

- [x] No web features presented as mandatory.
- [x] No separate organization CRUD presented as mandatory.
- [x] No invented acceptance rules presented as original assignment rules.
- [x] Implementation status and verification evidence are recorded without treating missing test coverage as missing functionality.
- [x] Database-backed verification and test database cleanup are recorded.
