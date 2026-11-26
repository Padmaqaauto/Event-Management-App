
# 🧪 Test Plan — Event Management System

## 1. Purpose

This document describes the testing approach and planned test scenarios for the Event Management System.

Testing will verify that the application behaves correctly, enforces business rules, stores data consistently, and works through both the console and web interfaces.

## 2. Testing Objectives

- Verify participant and organization management.
- Verify event creation and updates.
- Verify invitation creation and status updates.
- Verify duplicate invitation prevention.
- Verify event capacity rules.
- Verify attendance information.
- Verify PostgreSQL persistence.
- Verify console and web workflows.
- Verify both interfaces use the same application logic.
- Verify error handling and validation.

## 3. Testing Scope

### In Scope

- Unit testing
- Service testing
- Repository integration testing
- Database testing
- Console workflow testing
- Web workflow testing
- Cross-interface integration testing
- Transaction and capacity testing

### Out of Scope for the First Version

- Authentication and authorization testing.
- Email and SMS delivery testing.
- Payment testing.
- Mobile application testing.
- REST API testing.
- Large-scale performance and load testing.

## 4. Testing Tools

| Tool | Purpose |
|---|---|
| JUnit 5 | Unit and integration tests |
| Maven | Test execution and build |
| PostgreSQL | Database integration testing |
| pgAdmin | Manual database inspection |
| Apache Tomcat 10.1 | Web deployment and manual web testing |
| Browser | Web interface testing |
| GitHub Actions | Automated build and test execution |

## 5. Test Levels

### 5.1 Unit Testing

Test individual classes and methods independently.

Focus areas:

- Model validation.
- Service business rules.
- Event capacity calculations.
- Invitation status validation.
- Upcoming event filtering.
- Sorting and collection operations.

Repository dependencies should be replaced with test doubles where appropriate when testing services in isolation.

### 5.2 Repository Integration Testing

Test repository operations against a test database.

Focus areas:

- Insert records.
- Retrieve records.
- Update records.
- Delete records where permitted.
- Verify relationships.
- Verify unique constraints.
- Verify foreign key constraints.
- Verify parameterized queries.

Integration tests should use a controlled test database and must not rely on production or personal data.

### 5.3 Console Testing

Verify that:

- Menus are displayed correctly.
- Valid input is accepted.
- Invalid input produces understandable messages.
- Users can navigate between operations.
- Recoverable errors do not terminate the application.
- Console operations use the shared service layer.

### 5.4 Web Testing

Verify that:

- Pages are accessible through the expected routes.
- Forms submit correctly.
- Server-side validation works.
- Successful operations display confirmation.
- Validation errors are displayed safely.
- Controllers call the shared service layer.
- Data is displayed correctly.

### 5.5 Cross-Interface Integration Testing

Verify that data created or updated through one interface is visible through the other interface.

Examples:

- Create an event in the console and view it on the web.
- Create an event on the web and view it in the console.
- Create an invitation through one interface and view it through the other.
- Update an invitation response and verify the accepted participant count in both interfaces.

## 6. Functional Test Scenarios

### 6.1 Participant Management

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-P-01 | Register an individual with valid details | Participant is saved successfully |
| TC-P-02 | Register an individual with a missing first name | Validation error is returned |
| TC-P-03 | Register an individual with an invalid email | Validation error is returned |
| TC-P-04 | Register an individual using an existing email | Duplicate email is rejected |
| TC-P-05 | Register an organization representative for an existing organization | Representative is saved and linked to the organization |
| TC-P-06 | Register a representative without an organization | Registration is rejected |
| TC-P-07 | Register an individual with an organization ID | Registration is rejected |
| TC-P-08 | Retrieve a participant by ID | Correct participant details are returned |
| TC-P-09 | Update participant information | Updated information is persisted |

### 6.2 Organization Management

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-O-01 | Register an organization with valid details | Organization is saved |
| TC-O-02 | Register an organization without a name | Validation error is returned |
| TC-O-03 | Register an organization with an existing registration number | Duplicate value is rejected |
| TC-O-04 | Retrieve an organization | Correct organization details are returned |
| TC-O-05 | View organization representatives | Representatives linked to that organization are returned |

### 6.3 Event Management

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-E-01 | Create an event with valid details | Event is saved |
| TC-E-02 | Create an event without a title | Validation error is returned |
| TC-E-03 | Create an event without a location | Validation error is returned |
| TC-E-04 | Create an event with end time before start time | Event is rejected |
| TC-E-05 | Create an event with zero capacity | Event is rejected |
| TC-E-06 | Create an event with negative capacity | Event is rejected |
| TC-E-07 | Update event details | Updated information is persisted |
| TC-E-08 | List upcoming events | Only events with future start times are included |
| TC-E-09 | List upcoming events | Results are ordered by start date/time |
| TC-E-10 | Reduce capacity below accepted participant count | Capacity update is rejected |
| TC-E-11 | Reduce capacity to the accepted participant count | Capacity update is allowed |

### 6.4 Invitation Management

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-I-01 | Invite a registered participant to an event | Invitation is created with `PENDING` status |
| TC-I-02 | Invite the same participant to the same event again | Duplicate invitation is rejected |
| TC-I-03 | Invite the same participant to a different event | Invitation is allowed |
| TC-I-04 | Invite an unregistered participant | Invitation is rejected |
| TC-I-05 | Invite a participant after the event has started | Invitation is rejected |
| TC-I-06 | Change status from `PENDING` to `DECLINED` | Status is updated |
| TC-I-07 | Change status from `PENDING` to `ACCEPTED` when space is available | Status is updated |
| TC-I-08 | Change status to an unsupported value | Status update is rejected |
| TC-I-09 | Accept an invitation when event capacity is full | Acceptance is rejected |
| TC-I-10 | Accept an invitation after the event has started | Acceptance is rejected |
| TC-I-11 | Change an accepted invitation to declined before the event starts | Status is updated and capacity becomes available |
| TC-I-12 | Accept an invitation that is already accepted | Accepted count is not increased again |
| TC-I-13 | Change a response after the event has started | Update is rejected |

### 6.5 Attendance Management

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-A-01 | Retrieve attendance list for an event | Only accepted participants are returned |
| TC-A-02 | Retrieve accepted participant count | Correct number is returned |
| TC-A-03 | Calculate available places | Capacity minus accepted count is returned |
| TC-A-04 | Event has no accepted invitations | Attendance list is empty |
| TC-A-05 | Participant has invitations to multiple events | Correct event list is returned |

## 7. Database and Transaction Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-DB-01 | Insert a participant with valid data | Record is persisted |
| TC-DB-02 | Insert a participant with a duplicate email | Unique constraint prevents insertion |
| TC-DB-03 | Insert an invalid participant type | Check constraint rejects the record |
| TC-DB-04 | Insert an individual linked to an organization | Check constraint rejects the record |
| TC-DB-05 | Insert an invitation with a duplicate event-participant pair | Unique constraint rejects the record |
| TC-DB-06 | Insert an invitation with an invalid status | Check constraint rejects the record |
| TC-DB-07 | Insert an invitation referencing a missing event | Foreign key constraint rejects the record |
| TC-DB-08 | Accept an invitation with available capacity | Transaction commits successfully |
| TC-DB-09 | Accept an invitation when capacity is full | Transaction rolls back without changing status |
| TC-DB-10 | Two participants attempt to accept the final available place concurrently | Only one acceptance succeeds |
| TC-DB-11 | A transaction fails during invitation update | No partial update is committed |

Concurrency testing should verify the transaction and event-row locking strategy using multiple database connections.

## 8. Console Interface Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-C-01 | Start the console application | Main menu is displayed |
| TC-C-02 | Select a valid menu option | Correct menu or operation opens |
| TC-C-03 | Enter an invalid menu option | Error message is displayed |
| TC-C-04 | Enter text where a number is expected | Input is handled without application termination |
| TC-C-05 | Complete a valid participant registration | Success message is displayed |
| TC-C-06 | Complete a valid event creation | Success message is displayed |
| TC-C-07 | Select exit | Console application terminates normally |

## 9. Web Interface Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-W-01 | Open the dashboard | Dashboard is displayed |
| TC-W-02 | Open participant management | Participant page is displayed |
| TC-W-03 | Submit valid participant details | Participant is saved |
| TC-W-04 | Submit invalid participant details | Validation errors are displayed |
| TC-W-05 | Create an event using the web form | Event is saved |
| TC-W-06 | Submit an invalid event time range | Validation error is displayed |
| TC-W-07 | Create a duplicate invitation | Duplicate invitation is rejected |
| TC-W-08 | Accept an invitation when capacity is full | Acceptance is rejected and an error is displayed |
| TC-W-09 | Open an event attendance page | Accepted participants are displayed |
| TC-W-10 | Submit a data-changing action using the expected HTTP method | Action is processed correctly |

## 10. Cross-Interface Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| TC-X-01 | Create an individual in console and view it on web | Same participant is displayed |
| TC-X-02 | Create an organization on web and view it in console | Same organization is displayed |
| TC-X-03 | Create an event in console and view it on web | Same event is displayed |
| TC-X-04 | Create an invitation on web and view it in console | Same invitation is displayed |
| TC-X-05 | Update invitation status in console and view it on web | Updated status is displayed |
| TC-X-06 | Accept an invitation through one interface | Both interfaces show the same accepted count |
| TC-X-07 | Compare available places in both interfaces | Both interfaces show the same value |

## 11. Regression Testing

After fixing a defect or changing a business rule:

- Re-run the affected unit tests.
- Re-run related repository tests.
- Re-run affected console or web workflow tests.
- Run the full Maven verification build.
- Confirm GitHub Actions passes.

## 12. Entry Criteria

Testing can begin when:

- The relevant feature has been implemented.
- Required database tables are available.
- The application builds successfully.
- Test configuration is available.
- Test data can be created or reset.

## 13. Exit Criteria

A feature can be considered tested when:

- Planned tests have been executed.
- Expected results match actual results.
- Critical defects are resolved.
- Regression tests pass.
- Test results are recorded.

The project is ready for final demonstration when the core functional and integration scenarios pass.

## 14. Test Execution Record

Use the following table to record actual test results.

| Test ID | Actual Result | Status | Defect / Notes |
|---|---|---|---|
| TC-P-01 |  | Not Run |  |
| TC-E-01 |  | Not Run |  |
| TC-I-01 |  | Not Run |  |
| TC-A-01 |  | Not Run |  |
| TC-DB-08 |  | Not Run |  |
| TC-C-01 |  | Not Run |  |
| TC-W-01 |  | Not Run |  |
| TC-X-01 |  | Not Run |  |

Suggested status values:

- Not Run
- Passed
- Failed
- Blocked

---

**Document Status:** Test Planning
