# Test Plan - Event Management System

> **Verification limitations:** The historical local database-backed verification and the latest CI result are different runs. The local run passed all 196 tests against the isolated PostgreSQL test database. CI run #146 reported 196 tests but skipped 53 JDBC integration tests because the workflow does not provide a PostgreSQL test service or test-database credentials. Skipped tests are not passed tests. The documented console smoke test verifies startup and exit only; it is not automated menu-by-menu end-to-end testing. None of these historical tests were rerun during the documentation correction.

## 1. Scope

Testing focuses on the standalone console application:

- Domain validation.
- Participant, event, invitation, and organizer services.
- JDBC repositories and PostgreSQL persistence.
- Duplicate invitation prevention.
- Invitation status and capacity behavior.
- Transaction commit/rollback and concurrent acceptance.
- Console dispatch and recoverable input-error handling (inspected; individual workflows are not covered by automated end-to-end tests).
- Maven build verification.

Browser, Tomcat, Spring, MockMvc, authentication, and cross-interface testing are outside the assignment scope.

## 2. Test Framework

- JUnit 5.
- Maven Surefire through `mvn test` / `mvn verify`.
- PostgreSQL integration database for JDBC repository tests.
- Fake repository implementations for isolated service tests.

Mockito is not currently configured in `pom.xml`.

## 3. Unit Test Areas

### Participant

- Individual participant creation and validation.
- Organization participant creation and validation.
- Polymorphic display names.
- Invalid names, email, phone, and participant IDs.

### Event

- Valid event creation.
- Blank title/location validation.
- Null start/end validation.
- End-before/equal-start validation.
- Zero/negative capacity validation.
- Retrieved-event constructor validation.

### Invitation

- New invitations start as `PENDING`.
- Valid enum values.
- Status updates.
- Filtering event invitations by each supported status and preserving the all-status listing.
- Duplicate invitation rejection.
- Case-insensitive participant and organizer email uniqueness checks and
  10-digit participant phone validation and uniqueness checks during console
  entry and in the service/database layers. An optional +46 prefix is stripped
  for comparison; phone uniqueness applies only to participant records.
  Organizer phone numbers are not stored.
- Capacity available/full behavior.
- Available spots are recalculated after an invitation status changes.
- Already-accepted invitation behavior.
- Available places calculation.

### Event and Organizer Services

- CRUD operations.
- Missing records.
- Upcoming-event filtering and chronological sorting.
- Organizer retrieval.

## 4. Repository Integration Areas

Repository tests use the isolated PostgreSQL database `event_management_test` at `localhost:5434`. The shared test-only helper `se.lexicon.eventmanagement.testutil.TestDatabaseSupport` validates the configured JDBC URL before returning a `DatabaseConnection`; it rejects missing, malformed, or unexpected URLs, including the application database `event_management`. This restriction is test-only and does not change production connection configuration.

Before running the JDBC repository tests:

1. Create `event_management_test` and apply `src/main/resources/schema.sql`.
2. Set `DB_URL` to `jdbc:postgresql://localhost:5434/event_management_test`.
3. Configure `DB_USERNAME` and `DB_PASSWORD` securely through environment variables.
4. Run the integration tests:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5434/event_management_test'
mvn '-Dtest=JdbcEventRepositoryTest,JdbcInvitationRepositoryTest,JdbcOrganizerRepositoryTest,JdbcParticipantRepositoryTest' test
```

Do not run these tests against `event_management` or any database containing user data. The tests create their own fixtures with generated IDs and clean up only those records. Event and invitation fixtures delete dependent events/invitations before their organizer and participant fixtures.

Repository integration coverage includes:

- Participant insert, update, find, list, and delete.
- Event insert, update, find, list, and delete.
- Organizer retrieval.
- Invitation insert, find, list, update, and delete.
- Duplicate event-participant pair prevention.
- Duplicate participant phone numbers with equivalent formatting.
- Foreign-key behavior.
- Cascade delete behavior.
- Accepted invitation capacity transaction.
- Transaction rollback.
- Concurrent acceptance of the final available place.

Integration tests must not use personal or demonstration database records. If `DB_URL` is missing or points anywhere other than the approved test database endpoint, the safety guard fails before test SQL can execute.

On the isolated test database, the updated audit found zero duplicate
participant emails, organizer emails, or canonical phone groups, but one
legacy phone value with only nine local digits. The revised canonical unique
phone index was applied and verified after the duplicate audit. The
10-digit-check migration in
`src/main/resources/migrations/phone_number_format.sql` was not applied because
it would reject that existing row. A transactional validation attempt failed
as expected and rolled back; no row was changed or deleted. The full Maven
suite passed against the isolated database (248 tests, 0 failures or errors),
with that check-constraint migration still pending.

The console dispatch and workflows were inspected in `ConsoleMenuRunner`. The only documented console execution is an exit-only smoke run using input `0`; it displayed the menu and exited normally without invoking a database operation. It is not automated menu-by-menu end-to-end testing.

Console input is read one line at a time; it does not use `Scanner.nextInt()` or
`nextLong()`, so invalid numeric tokens are consumed and cannot trap the menu in
an `InputMismatchException` loop.

Automated `ConsoleMenuRunnerTest` coverage:

- Blank, alphabetic, negative, decimal, and very large menu choices report an
  error and recover; option `0` exits.
- EOF at the main menu exits normally.
- A past event start is rejected immediately, before the end-time prompt, and
  the repository is not called.
- Invalid and impossible start dates are rejected before the end-time prompt.
- Zero, negative, non-numeric, and out-of-range capacities are rejected before
  the organizer prompt.
- A valid future event is persisted before success is displayed.
- Duplicate event, organizer, and invitation save failures show entity-specific
  messages and do not display success; duplicate invitation SQL mapping is
  covered by the JDBC test but requires the isolated test database to run.
- A participant phone duplicate using alternate international formatting is
  rejected before the repository save.

The service/domain automated tests also cover the past/equal-to-clock/future
event boundaries, historical event loading, unchanged historical schedules,
changed past schedules, and capacity rules for invitation acceptance. The
console runner test verifies the attendance list excludes pending and declined
participants. JDBC tests are compiled but require the isolated test database
before execution.

Database exceptions are shown to users with an operation-level message while
their full exception/cause is sent to `System.Logger`; unexpected programming
exceptions are not swallowed by a blanket catch.

### Menu-by-menu manual verification matrix

Run these scenarios only after confirming the application points to the
intended manual database. Do not use manual delete/update scenarios against
existing demonstration records; create uniquely named disposable fixtures.

| Menu | Happy path | Negative/boundary checks and expected result |
|---|---|---|
| 0 Exit | Exit after an operation and from the idle menu. | Blank, alphabetic, negative, decimal, or out-of-range menu choices show an error and return to the menu; EOF exits normally. |
| 1 Register Participant | Register an individual and an organization representative; verify the generated ID and option 11 details. | Blank names, organization/contact, email, or phone; invalid email; invalid participant type; phone values other than 10 local digits; field longer than its schema limit. Error before later prompts/persistence. A repeated participant email, ignoring case and surrounding whitespace, immediately displays “Participant email already exists.” A repeated phone number with spaces, hyphens, dots, slashes, parentheses, or optional `+46` prefix displays “Participant phone number already exists.” |
| 2 Create Event | Create a future event with a registered organizer; verify success and option 7 details. | Blank title/description/location; malformed or impossible date; start in past or equal to now; end before/equal to start; zero/negative/non-numeric/overflow capacity; invalid or missing organizer. Each error appears at the offending field and failed creation is not persisted. If the deployed database has a unique event constraint, duplicate failures display “Event already exists”; the checked-in schema defines no event uniqueness rule. |
| 3 Update Event | Update title, description, location, dates, and capacity using a disposable event. | Invalid/missing ID, blank required fields, malformed dates, end before/equal to start, non-positive capacity, missing organizer, or capacity below accepted count. Verify all stored values remain unchanged after failure. Metadata-only edits to historical events remain possible if their existing schedule is unchanged. |
| 4 Delete Event | Delete a disposable event and verify it is absent; verify its invitations are removed by the documented FK cascade. | Blank, malformed, zero, negative, missing ID, and repeat delete show an error/not-found result. Confirm the application database `event` table restricts deleting an organizer that still owns events. |
| 5 Invite Participant | Invite both participant types to an event; verify `PENDING` and the option 8/9 listings. | Blank, malformed, zero, negative, or missing event/participant IDs; duplicate event-participant pair displays “This participant has already been invited to this event.” Verify no duplicate record is created. Invitation eligibility for historical events is not specified by current requirements. |
| 6 Update Invitation Status | Exercise `PENDING` to `ACCEPTED` and `DECLINED`; verify capacity only counts accepted invitations. | Blank/unsupported status, invalid/missing invitation ID, and full event. Failed acceptance leaves the stored status unchanged. All enum-to-enum transitions (including same-status submissions and changes after event start) are currently allowed; see unresolved policy questions below. |
| 7 View Upcoming Events | Display multiple future events and confirm ascending start-time order and organizer/details. | Empty list and events whose start time is at/before now. “Upcoming” currently means start time is in the future; an ongoing event is therefore excluded. |
| 8 View Participants and Invitations | View a disposable event with individual/organization participants and mixed statuses; exercise all four filters. | Missing event, no invitations, and filters with no matching status display clear empty/not-found messages. |
| 9 View Events for Participant | View multiple invitations for each participant type and verify status/event details. | Missing participant and participant without invitations display clear not-found/empty messages. |
| 10 View Attendance | View an event with accepted, pending, and declined invitations. | Only `ACCEPTED` participants appear; no accepted invitations and missing event display clear messages. |
| 11 View All Participants | View individual and organization participants and verify type-specific display names and totals. | Empty table displays “No participants found”; confirm no duplicate output for each stored row. |
| 12 Register Organizer | Register an organizer, then use its ID to create a disposable event. | Blank name/email, invalid email, and values beyond schema limits show field-level errors. A repeated organizer email, ignoring case and surrounding whitespace, immediately displays “Organizer email already exists.” |

### Safe JDBC verification procedure

1. Confirm the test database is `event_management_test` on `localhost:5434`;
   create it and apply `src/main/resources/schema.sql` if necessary.
2. The schema defines case-insensitive unique organizer and participant
   emails, canonicalized participant phone numbers, and unique invitation
   `(event_id, participant_id)` pairs. Phone numbers are unique only within
   participant records; organizers do not store phone numbers, and participant
   and organizer values are not compared across tables. Participant phones
   must contain exactly 10 local digits; +46 is an optional prefix. It does
   not define unique event fields. Before applying schema changes to an
   existing database, audit existing values; indexes or checks will fail if
   duplicates or invalid phone values remain.
   Read-only audit queries:

```sql
SELECT lower(email), COUNT(*)
FROM public.participants
GROUP BY lower(email)
HAVING COUNT(*) > 1;

WITH canonical_numbers AS (
    SELECT CASE
               WHEN LEFT(REGEXP_REPLACE(
                   BTRIM(phone_number),
                   '[[:space:]()./-]',
                   '',
                   'g'
               ), 3) = '+46'
               THEN SUBSTRING(REGEXP_REPLACE(
                   BTRIM(phone_number),
                   '[[:space:]()./-]',
                   '',
                   'g'
               ) FROM 4)
               ELSE REGEXP_REPLACE(
                   BTRIM(phone_number),
                   '[[:space:]()./-]',
                   '',
                   'g'
               )
           END AS canonical_phone
    FROM public.participants
)
SELECT canonical_phone, COUNT(*)
FROM canonical_numbers
GROUP BY canonical_phone
HAVING COUNT(*) > 1;

WITH canonical_numbers AS (
    SELECT id, phone_number,
           CASE
               WHEN LEFT(REGEXP_REPLACE(
                   BTRIM(phone_number),
                   '[[:space:]()./-]',
                   '',
                   'g'
               ), 3) = '+46'
               THEN SUBSTRING(REGEXP_REPLACE(
                   BTRIM(phone_number),
                   '[[:space:]()./-]',
                   '',
                   'g'
               ) FROM 4)
               ELSE REGEXP_REPLACE(
                   BTRIM(phone_number),
                   '[[:space:]()./-]',
                   '',
                   'g'
               )
           END AS canonical_phone
    FROM public.participants
)
SELECT id, phone_number
FROM canonical_numbers
WHERE canonical_phone !~ '^[0-9]{10}$';

SELECT lower(email), COUNT(*)
FROM public.organizer
GROUP BY lower(email)
HAVING COUNT(*) > 1;
```
3. Set `DB_URL` to exactly
   `jdbc:postgresql://localhost:5434/event_management_test` and configure
   credentials through environment variables without printing or committing
   them.
4. Confirm `TestDatabaseSupport` rejects any other database URL.
5. Run JDBC tests only after the above checks. The test fixtures use generated
   records and clean up their own rows. Do not run these tests against
   `event_management`.

The application still uses its existing local/application configuration for
manual console testing; this test setup must not be copied into application
properties.

### Unresolved business-rule questions

- Should invitations be allowed for events that have already started or ended?
- Should invitation statuses be immutable after an event starts?
- Are same-status submissions valid, and should any transitions (for example
  `ACCEPTED` to `DECLINED`) be disallowed? Current tests and implementation
  permit all defined transitions.
- Unique values are participant email (case-insensitive within participants),
  participant phone number (after normalization within participants),
  organizer email (case-insensitive within organizers), and the
  `event_id`/`participant_id` invitation pair. Organizer records do not store a
  phone number. Event, participant, organizer, and invitation IDs are database
  primary keys.
- Event title, description, location, and schedule are not unique fields; the
  schema permits distinct events with the same details.
- Existing databases created before email/phone uniqueness indexes were added
  must be audited for duplicates and invalid phone values before migration.
  For an existing database, apply `migrations/phone_number_format.sql` only
  after both phone audit queries return no rows. Do not repair or delete
  existing records automatically.
- Should an ongoing event be included in “upcoming” results? Current behavior
  filters by future start time.
## 6. Data Integrity Scenarios

Database tests should verify:

- Case-insensitive participant and organizer email uniqueness indexes and a
  formatting-normalized participant phone uniqueness index.
- Participant email and phone validation.
- Participant type constraints.
- Individual and organization participant field rules.
- Event capacity greater than zero.
- Event end time later than start time.
- Unique `(event_id, participant_id)` invitations.
- Supported invitation status values.
- Event and participant foreign keys.
- Cascade deletion for invitations.

## 7. Verification Evidence and Current Test Status

### Historical local database-backed verification

During the available-spots implementation associated with PR #46 (the exact local test execution date is not independently recorded), `mvn clean verify` reported **196 passed, 0 failures, 0 errors, and 0 skipped**. It ran against the dedicated isolated PostgreSQL test database. This is historical local evidence, not a test run performed during the documentation correction.

### Latest GitHub Actions run #146

- **Date/time:** 2026-12-04 13:39 UTC
- **Commit:** `a38eb5b`
- **Result:** 196 tests reported, 0 failures, 0 errors, **53 skipped**
- **Skipped tests:** All 53 belong to `JdbcEventRepositoryTest`, `JdbcInvitationRepositoryTest`, `JdbcOrganizerRepositoryTest`, and `JdbcParticipantRepositoryTest`.

The workflow configures JDK 25 and runs `mvn --batch-mode --no-transfer-progress clean verify`, but it does not configure a PostgreSQL service or test-database credentials. `TestDatabaseSupport` aborts the JDBC integration tests when required database configuration is unavailable. The CI job and JAR artifact upload succeeded, but the skipped JDBC tests must not be described as passed.

### Other historical targeted verification

A separate model/service/database-URL safety selection was recorded on December 4, 2026, using the available JDK 27 runtime: **137 tests, 0 failures, 0 errors, 0 skipped**. This was not a full Java 25 verification and is not the latest CI result.

The required JDBC test endpoint is `jdbc:postgresql://localhost:5434/event_management_test`. FR-10 implementation is present; its local integration-test evidence is historical, while the latest CI run skipped the JDBC suites.

### Sorting and console coverage limitations

`EventService.getUpcomingEvents()` sorts by `Event::getStartDateTime`, whose `LocalDateTime` comparison includes date and time. `EventServiceTest` verifies chronological ordering across dates. A direct test for two events on the same date with different start times was not identified; this is a test coverage limitation, not a missing production feature.

The console smoke test verifies application startup, menu display, and exit using option `0` only. It does not execute individual menu workflows or serve as automated menu-by-menu end-to-end testing. Web-controller tests are outside the console assignment.
