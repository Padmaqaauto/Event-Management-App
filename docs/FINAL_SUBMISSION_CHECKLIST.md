# Final Submission Checklist

## Functional Requirements

| ID | Requirement | Final status | Evidence |
|---|---|---|---|
| FR-01 | Register individual and organization participants. | COMPLETE | Menu option 1; participant service/model and repository test classes. |
| FR-02 | Create and manage events with required details. | COMPLETE | Menu options 2–4; model validation, service and JDBC repository. |
| FR-03 | Invite participants to events. | COMPLETE | Menu option 5; invitation service and repository. |
| FR-04 | Update invitation status. | COMPLETE | Menu option 6; service and transactional repository implementation. |
| FR-05 | Prevent duplicate invitations. | COMPLETE | Service check and schema unique event-participant pair. |
| FR-06 | Prevent capacity overbooking. | COMPLETE | Service check and transactional JDBC capacity check implementation. |
| FR-07 | View upcoming events. | COMPLETE | Menu option 7; future events are sorted chronologically and displayed with available spots calculated by `InvitationService.getAvailableSpots(Event)`. |
| FR-08 | View participants/invitations for an event. | COMPLETE | Menu option 8; invitations can be shown as ALL, PENDING, ACCEPTED, or DECLINED using `InvitationService.filterInvitationsByStatus(...)`. |
| FR-09 | View events for a participant. | COMPLETE | Menu option 9; invitation lookup by participant ID. |
| FR-10 | Store and retrieve data using SQL/JDBC. | COMPLETE | Historical local `mvn clean verify` during available-spots implementation (PR #46; exact local run date not independently recorded): 196 passed, 0 failures, 0 errors, 0 skipped against the isolated PostgreSQL test database. Latest CI run #146 reported 196 tests, 0 failures, 0 errors, and 53 skipped JDBC integration tests. |
| FR-11 | Provide a menu-driven console interface. | COMPLETE | `ConsoleMenu` lists options 0–12. The recorded smoke test verifies menu startup and exit only; individual menu workflows were not verified end-to-end. |

## Domain Model and OOP

- [x] `Event`, `Participant`, `Organizer`, `Invitation`, and `InvitationStatus` are represented.
- [x] Individual and organization participant subtypes are present.
- [x] UML documents the actual domain relationships.
- [x] Encapsulation, abstraction, and polymorphism are used.
- [x] Constructors validate key domain invariants.
- [x] No separate organization CRUD/entity was invented.

## Collections and Functional Programming

- [x] Collections and streams are used in service operations.
- [x] Upcoming events are filtered and chronologically sorted by `LocalDateTime`; option 7 displays available spots.
- [x] Option 8 filters event invitations by ALL, PENDING, ACCEPTED, or DECLINED.
- [ ] A direct same-date/different-time chronological sorting test was not identified (coverage limitation; sorting is implemented).
- [x] Accepted invitations are counted for capacity and attendance.
- [x] `InvitationService.getAvailableSpots()` calculates available places and has unit coverage.

## SQL and JDBC

- [x] Schema statically describes four application tables and relationships.
- [x] Primary keys, foreign keys, relevant checks, invitation-pair uniqueness, and cascade/restrict behavior are defined.
- [x] JDBC uses prepared statements, generated IDs, and try-with-resources.
- [x] Invitation acceptance repository implementation has transaction and rollback logic.
- [x] Apply and verify schema against the isolated PostgreSQL test database (earlier verification).
- [x] Historical local `mvn clean verify` during available-spots implementation (PR #46; exact local run date not independently recorded; 196 passed, 0 failures, 0 errors, 0 skipped against isolated PostgreSQL).
- [x] Latest CI run #146 (2026-12-04 13:39 UTC, commit `a38eb5b`): 196 reported, 0 failures, 0 errors, 53 skipped; all skipped tests are from the four JDBC repository suites.

## UML and Documentation

- [x] Domain class diagram exists.
- [x] DAO/repository, service, and application layer diagrams exist.
- [x] README, requirements, implementation status, test plan, project summary, completion report, and this checklist are present.
- [x] Out-of-scope web technologies are labelled optional, not mandatory.
- [x] Assignment scope and verification evidence are documented.

## Tests and Evidence

- [x] Historical local database-backed verification is recorded separately from CI.
- [x] CI reporting distinguishes skipped JDBC tests from passing tests.
- [x] Exit-only console smoke run displayed the menu and exited normally.
- [ ] Automated menu-by-menu end-to-end console workflows are not verified.

## Git Requirements

- [x] Repository uses Git with meaningful feature commits.
- [x] PRs #44, #45, and #46 are merged into `main`; current `origin/main` is `a38eb5b`.
- [x] Documentation index commit `de50fb6` is present on `docs/align-documentation-with-implementation`.

## Final Readiness Assessment

**READY FOR SUBMISSION.** The 11 functional requirements have implementation evidence. Historical local verification exercised the JDBC suites against isolated PostgreSQL; the latest CI run skipped those suites because its required database configuration was unavailable. The current documented console smoke test covers startup and exit only.
