# 📋 Requirements — Event Management System

## 🎯 1. Project Purpose

The Event Management System is a console-based application designed to help community center staff manage events and their participants.

Staff can register individuals and organization representatives, create events, invite participants, manage invitation responses, and view attendance information.

The application stores and retrieves information using a relational database through SQL and JDBC.

> **Project scope:** This assignment focuses on a Java console application. A web interface, authentication, and web deployment are outside the mandatory scope.

## ⚙️ 2. Functional Requirements

### 👥 FR-01: Register Participants

The system shall allow staff to register participants.

Supported participant types:
- Individual participants.
- Representatives of companies or organizations.

### 📅 FR-02: Create and Manage Events

The system shall allow staff to create and manage events.

An event shall contain:
- Title.
- Description.
- Start date and time.
- End date and time.
- Location (room or address).
- Maximum participant capacity.

### ✉️ FR-03: Invite Participants

The system shall allow staff to invite registered participants to an event.

A newly created invitation shall have the status `PENDING`.

### 🔄 FR-04: Update Invitation Status

The system shall allow invitation statuses to be updated.

Supported statuses:
- `PENDING`
- `ACCEPTED`
- `DECLINED`

### 🚫 FR-05: Prevent Duplicate Invitations

The system shall prevent the same participant from being invited more than once to the same event.

### 👤 FR-06: Prevent Event Overbooking

The system shall prevent the number of accepted invitations from exceeding the event's maximum participant capacity.

### 📆 FR-07: View Upcoming Events

The system shall display upcoming events.

### 📋 FR-08: View Participants Invited to an Event

The system shall display the participants invited to a selected event.

### 🔎 FR-09: View Events for a Participant

The system shall display the events to which a selected participant has been invited.

### 🗄️ FR-10: Store and Retrieve Data Using SQL and JDBC

The system shall store and retrieve application data using a relational database and JDBC.

The application shall support the necessary database operations, including:
- Inserting records.
- Updating records.
- Deleting records.
- Retrieving records.

### 💻 FR-11: Provide a Console Menu

The system shall allow staff to interact with the application through a menu-driven console interface.

## 📐 3. Business Rules and Validation

The following rules support the functional requirements:

| ID | Business Rule |
|---|---|
| BR-01 | Event capacity must be greater than zero. |
| BR-02 | An invitation must belong to an event and a participant. |
| BR-03 | A new invitation starts with `PENDING` status. |
| BR-04 | The same participant cannot receive duplicate invitations for the same event. |
| BR-05 | Only invitations with `ACCEPTED` status count towards event capacity. |
| BR-06 | The number of accepted invitations must not exceed event capacity. |
| BR-07 | Invitation status must be one of the supported statuses: `PENDING`, `ACCEPTED`, or `DECLINED`. |

## 🧩 4. Domain Modeling and Object-Oriented Programming

The application shall use an appropriate object-oriented domain model to represent the event management scenario.

The implementation shall demonstrate:

- Encapsulation through appropriately defined classes and fields.
- Abstraction through suitable interfaces and class responsibilities.
- Polymorphism where appropriate to the domain model.
- Correct relationships between events, participants, invitations, and organizers.
- Meaningful class and method names following Java naming conventions.
- Focused classes with clear responsibilities.
- Comments explaining the purpose of classes, methods, and important logic.

A UML class diagram shall represent the application's domain model and its relationships.

## 🔄 5. Collections and Functional Programming

The application shall demonstrate the use of Java Collections, Streams, and Lambda expressions where appropriate.

Examples include:

- Filtering upcoming events.
- Searching invitations by status.
- Sorting events by date and time.
- Listing available event places based on accepted invitations.

## 🗃️ 6. Database Integration

The application shall use SQL and JDBC to communicate with a relational database.

The implementation shall demonstrate:

- Creating and managing the database structure.
- Connecting the Java application to the database.
- Inserting, updating, deleting, and retrieving records.
- Using appropriate SQL statements for database operations.
- Managing relationships between related records.

Suggested database entities include:
- Participants.
- Events.
- Invitations.

Additional tables may be used where required by the implemented domain model.

## 🧹 7. Code Quality and Exception Handling

The application shall follow clean coding practices:

- Use readable and maintainable Java code.
- Give classes and methods clear responsibilities.
- Use appropriate exception handling.
- Avoid unnecessary or unused code.
- Validate relevant input and domain data.
- Provide understandable feedback when operations fail.

## 🌿 8. Version Control

The project shall use Git for version control.

The development process shall demonstrate:

- Maintaining the project in a Git repository.
- Making frequent, meaningful commits.
- Using clear commit messages.
- Creating at least one separate development branch and merging it into the main branch.

## ✅ 9. Acceptance Criteria

The assignment will be considered complete when the application demonstrates the following:

- [x] Staff can register individual participants and organization representatives.
- [x] Staff can create and manage events.
- [x] Event time ranges and positive capacity are validated.
- [x] Staff can invite participants to events.
- [x] Duplicate invitations are prevented.
- [x] Invitation statuses can be managed using the supported statuses.
- [x] Accepted invitations cannot exceed event capacity.
- [x] Upcoming events can be displayed.
- [x] Participants invited to a selected event can be displayed.
- [x] Events for a selected participant can be displayed.
- [x] Attendance information can be displayed using accepted invitations.
- [x] Application data is stored and retrieved using SQL and JDBC.
- [x] Staff can interact with the application through a console menu.
- [x] The implementation demonstrates the required OOP, domain modeling, Collections, Streams, and Lambda concepts.
- [ ] Console workflow coverage and schema verification should be completed before final delivery.

---

**📌 Document Status:** Aligned with Instructor Requirements