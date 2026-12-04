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
| FR-07 | View upcoming events. | COMPLETE | Menu option 7; stream filter and chronological sorting. |
| FR-08 | View participants/invitations for an event. | COMPLETE | Menu option 8; invitation lookup by event ID. |
| FR-09 | View events for a participant. | COMPLETE | Menu option 9; invitation lookup by participant ID. |
| FR-10 | Store and retrieve data using SQL/JDBC. | COMPLETE | Isolated PostgreSQL verification: 51 tests across four JDBC repository classes; full `mvn clean verify`: 186 passed, 0 failures, 0 errors, 0 skipped; test database cleanup verified. Merged through PR #42. |
| FR-11 | Provide a menu-driven console interface. | COMPLETE | Menu options 0–12; startup and exit smoke run succeeded. |

## Domain Model and OOP

- [x] `Event`, `Participant`, `Organizer`, `Invitation`, and `InvitationStatus` are represented.
- [x] Individual and organization participant subtypes are present.
- [x] UML documents the actual domain relationships.
- [x] Encapsulation, abstraction, and polymorphism are used.
- [x] Constructors validate key domain invariants.
- [x] No separate organization CRUD/entity was invented.

## Collections and Functional Programming

- [x] Collections and streams are used in service operations.
- [x] Upcoming events are filtered and sorted.
- [x] Accepted invitations are counted for capacity and attendance.
- [x] Event invitations can be filtered by all statuses, pending, accepted, or declined.
- [x] `InvitationService.getAvailableSpots()` calculates available places and has unit coverage.
- [x] Upcoming event listings display available spots using the invitation service calculation.

## SQL and JDBC

- [x] Schema statically describes four application tables and relationships.
- [x] Primary keys, foreign keys, relevant checks, invitation-pair uniqueness, and cascade/restrict behavior are defined.
- [x] JDBC uses prepared statements, generated IDs, and try-with-resources.
- [x] Invitation acceptance repository implementation has transaction and rollback logic.
- [x] Apply and verify schema against the isolated PostgreSQL test database (earlier verification).
- [x] Run JDBC tests against `jdbc:postgresql://localhost:5434/event_management_test` (51 passed across four repository test classes).
- [x] Full `mvn clean verify` (186 passed, 0 failures, 0 errors, 0 skipped; earlier verification).

## UML and Documentation

- [x] Domain class diagram exists.
- [x] DAO/repository, service, and application layer diagrams exist.
- [x] README, requirements, implementation status, test plan, project summary, completion report, and this checklist are present.
- [x] Out-of-scope web technologies are labelled optional, not mandatory.
- [x] Assignment scope and verification evidence are documented.

## Tests and Evidence

- [x] Selected model/service/URL-guard tests executed: 137 passed, 0 failures, 0 errors, 0 skipped on JDK 27.
- [x] Exit-only console smoke run displayed menu and exited normally.
- [x] JDBC integration verified against the isolated PostgreSQL test database.
- [x] Full Maven verification passed.

## Git Requirements

- [x] Repository uses Git with meaningful feature commits.
- [x] Feature branches have been merged into `main`; evidence includes merge commit `cf54e97` for organizer registration.
- [x] Documentation closure is isolated on `docs/finalize-assignment-documentation`.
- [ ] Documentation closure commit created after user confirmation.

## Final Readiness Assessment

**READY FOR SUBMISSION.** All 11 functional requirements are complete. FR-10 is supported by successful isolated PostgreSQL integration and full Maven verification.

The documentation closure commit remains pending user confirmation; no documentation commit has been created for this closure update.
