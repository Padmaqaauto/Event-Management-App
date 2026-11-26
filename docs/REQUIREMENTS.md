
# 📋 Requirements — Event Management System

## 1. Purpose

This document defines the functional and non-functional requirements for the Event Management System.

The application will support community center staff in managing participants, organizations, events, invitations, and attendance.

It will provide both a console interface and a web interface using the same application logic and PostgreSQL database.

## 2. Functional Requirements

### 2.1 Participant Management

**FR-01: Register an Individual**

The system shall allow staff to register an individual participant.

Required information:

- First name
- Last name
- Email address

Optional information:

- Phone number

**FR-02: Register an Organization**

The system shall allow staff to register an organization.

Required information:

- Organization name

Optional information:

- Registration number
- Contact information, if included in the chosen design

**FR-03: Register an Organization Representative**

The system shall allow staff to register a person as a representative of an existing organization.

Required information:

- First name
- Last name
- Email address
- Organization
- Role or position, if provided

**FR-04: View Participants**

The system shall display registered participants.

**FR-05: View Participant Details**

The system shall display the details of a selected participant, including the associated organization for an organization representative.

**FR-06: Update Participant Details**

The system shall allow staff to update participant information.

**FR-07: Prevent Invalid Participant Records**

The system shall validate required fields and reject invalid participant information.

### 2.2 Event Management

**FR-08: Create an Event**

The system shall allow staff to create an event.

Required information:

- Title
- Description
- Start date and time
- End date and time
- Location
- Maximum participant capacity
- Organizer name or responsible staff contact

**FR-09: Validate Event Details**

The system shall validate event information before saving it.

Validation rules:

- Title must not be blank.
- Description must not be blank.
- Location must not be blank.
- End date and time must be later than start date and time.
- Capacity must be greater than zero.
- Required organizer information must be present.

**FR-10: Update an Event**

The system shall allow staff to update event information.

**FR-11: View Event Details**

The system shall display the details of a selected event.

**FR-12: List Upcoming Events**

The system shall display events whose start date and time are later than the current date and time.

**FR-13: Validate Event Capacity Changes**

The system shall prevent staff from reducing event capacity below the number of participants whose invitations are currently accepted.

### 2.3 Invitation Management

**FR-14: Invite a Participant**

The system shall allow staff to invite a registered participant to an event.

A new invitation shall initially have the status `PENDING`.

**FR-15: Prevent Duplicate Invitations**

The system shall prevent the same participant from receiving more than one invitation for the same event.

**FR-16: View Event Invitations**

The system shall display all invitations associated with a selected event.

**FR-17: View Participant Invitations**

The system shall display events for which a selected participant has an invitation.

**FR-18: Update Invitation Status**

The system shall allow an invitation response to be updated.

Supported statuses:

- `PENDING`
- `ACCEPTED`
- `DECLINED`

**FR-19: Validate Invitation Status**

The system shall reject unsupported invitation statuses.

**FR-20: Validate Acceptance Capacity**

When an invitation is changed to `ACCEPTED`, the system shall check whether the event has available capacity.

If no capacity is available, the system shall reject the acceptance and retain the existing invitation status.

**FR-21: Prevent Late Invitation Responses**

The system shall not allow an invitation to be accepted or changed after the event has started.

**FR-22: Handle Invitation Response Changes**

Before an event starts, a participant's response may be changed between the supported statuses.

Any transition to `ACCEPTED` must pass the event capacity validation.

An invitation that is already accepted must not be counted twice when its status is updated.

### 2.4 Attendance Management

**FR-23: Display Attendance List**

The system shall display participants with the status `ACCEPTED` for a selected event.

**FR-24: Display Accepted Participant Count**

The system shall display the number of accepted participants for an event.

**FR-25: Display Available Places**

The system shall display the remaining capacity for an event.

Available places shall be calculated as:

`Event capacity - Number of accepted invitations`

### 2.5 Console Interface

**FR-26: Provide a Console Menu**

The system shall provide a menu-driven console interface.

The menu shall provide access to:

- Participant management
- Organization management
- Event management
- Invitation management
- Attendance information
- Exit

**FR-27: Validate Console Input**

The console interface shall validate user input and provide understandable error messages.

**FR-28: Continue After Recoverable Errors**

The console application shall return to an appropriate menu after recoverable input or application errors instead of terminating unexpectedly.

### 2.6 Web Interface

**FR-29: Provide a Web Dashboard**

The web application shall provide a dashboard with useful event information.

**FR-30: Provide Participant Pages**

The web application shall support viewing, registering, and updating participants.

**FR-31: Provide Organization Pages**

The web application shall support viewing, registering, and updating organizations and their representatives.

**FR-32: Provide Event Pages**

The web application shall support creating, viewing, and updating events.

**FR-33: Provide Invitation Pages**

The web application shall support creating invitations, listing invitations, and updating invitation statuses.

**FR-34: Provide Attendance Pages**

The web application shall display accepted participants for a selected event.

**FR-35: Display Validation Errors**

The web application shall display understandable validation and application error messages.

### 2.7 Shared Application Logic

**FR-36: Share Business Logic**

Both interfaces shall use the same service layer.

**FR-37: Share Data Storage**

Both interfaces shall use the same PostgreSQL database through the repository layer.

**FR-38: Keep Presentation Logic Separate**

Console-specific and web-specific presentation logic shall remain in their respective interface layers.

Business rules shall not be duplicated in the views or controllers.

### 2.8 Database Operations

**FR-39: Persist Application Data**

The system shall store participant, organization, event, and invitation information in PostgreSQL.

**FR-40: Use JDBC**

The application shall use JDBC for relational database access.

**FR-41: Use Parameterized SQL**

Database operations shall use `PreparedStatement` for user-provided values.

**FR-42: Use Database Transactions**

Operations that require multiple dependent database steps shall use transactions.

In particular, invitation acceptance and event capacity validation shall be handled atomically.

## 3. Business Rules

| ID | Rule |
|---|---|
| BR-01 | Every participant must have a valid identity and required contact information. |
| BR-02 | An individual participant must not be linked to an organization. |
| BR-03 | An organization representative must be linked to an existing organization. |
| BR-04 | Every event must have a valid title, description, start, end, location, and capacity. |
| BR-05 | Event end date/time must be later than event start date/time. |
| BR-06 | Event capacity must be greater than zero. |
| BR-07 | The same participant can be invited only once to the same event. |
| BR-08 | New invitations cannot be created after the event has started. |
| BR-09 | Only `ACCEPTED` invitations consume event capacity. |
| BR-10 | Accepted participants must never exceed event capacity. |
| BR-11 | Accepting an invitation must check capacity within a database transaction. |
| BR-12 | An invitation response cannot be changed after the event has started. |
| BR-13 | Event capacity cannot be reduced below the accepted participant count. |
| BR-14 | Available places equal capacity minus accepted invitations. |

## 4. Non-Functional Requirements

### 4.1 Maintainability

- Follow clear package and class responsibilities.
- Separate model, controller, service, repository, and view concerns.
- Avoid duplicated business logic.
- Use meaningful class, method, and variable names.

### 4.2 Reliability

- Handle expected application errors.
- Validate input before saving information.
- Use database transactions for related operations.
- Prevent inconsistent invitation and capacity data.

### 4.3 Security

- Use `PreparedStatement` to reduce SQL injection risk.
- Keep database credentials outside source control.
- Do not commit passwords or secrets to Git.
- Validate user input on the server side.
- Encode or safely render user-provided values in web pages.
- Use POST requests for operations that change application data.
- Include CSRF protection before the web application is exposed beyond a trusted local environment.
- Do not display stack traces or sensitive database details to users.

**Important limitation:** Authentication and authorization are excluded from the first version. The first version must not be treated as a secure, publicly accessible staff application.

### 4.4 Performance

- Use appropriate database indexes.
- Avoid unnecessary database queries.
- Retrieve only the data required by each screen or operation.
- Use pagination if lists become large.

### 4.5 Usability

- Provide clear console menus.
- Display understandable error messages.
- Use consistent navigation in the web interface.
- Clearly identify required form fields.

### 4.6 Testability

- Keep business logic in service classes.
- Use repository interfaces where appropriate.
- Write unit tests for business rules.
- Write integration tests for database operations.
- Test important workflows through both interfaces.

## 5. Acceptance Criteria

The initial project will be considered functionally complete when:

- Staff can register individuals and organizations.
- Staff can register organization representatives.
- Staff can create and update events.
- Staff can invite participants to events.
- Duplicate invitations are rejected.
- Invitation statuses can be managed.
- Event capacity is enforced when invitations are accepted.
- Upcoming events can be displayed.
- Event invitations and participant events can be listed.
- Accepted participants can be displayed as an attendance list.
- The console application works.
- The web application deploys on Tomcat.
- Both interfaces use the same service and repository layers.
- Data is stored in PostgreSQL.
- Automated tests cover the important business rules.
- The Maven build completes successfully.

---

**Document Status:** Requirements Planning
