
# 🎟️ Event Management System

A Java-based Event Management System for a community center to create and manage events, register participants, send invitations, and track attendance.

The application will provide two interfaces: a **Console Application** and a **Web Application**. Both interfaces will share the same business logic, service layer, repositories, and PostgreSQL database.

---

## 📌 Project Overview

Community centers organize workshops, meetups, training sessions, and other events. This application helps staff manage these activities in one place.

Staff members can register individuals and organizations, create events, invite participants, and manage invitation responses.

Participants can be individuals or representatives of organizations.

The project focuses on applying Java programming, Object-Oriented Programming, database management, JDBC, and web application development.

## 🎯 Project Objectives

- Build an Event Management System using Java.
- Apply Object-Oriented Programming principles.
- Understand MVC architecture and layered application design.
- Work with Java Collections, Lambda Expressions, and Stream API.
- Connect Java applications to PostgreSQL using JDBC.
- Perform database CRUD operations.
- Develop both console-based and web-based interfaces.
- Apply exception handling and input validation.
- Write unit and integration tests.
- Practise Git, GitHub, pull requests, and Continuous Integration.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Main programming language |
| Maven | Build and dependency management |
| PostgreSQL | Relational database |
| JDBC | Database connectivity |
| Java Servlets | Web request handling |
| JSP | Dynamic web pages |
| HTML and CSS | Web interface |
| Apache Tomcat 10.1 | Web application server |
| JUnit 5 | Unit and integration testing |
| Git and GitHub | Version control and collaboration |
| GitHub Actions | Continuous Integration |

The web application will use Jakarta Servlet APIs compatible with Tomcat 10.1.

## 🏗️ Application Architecture

The application will follow MVC principles with separate service and repository layers.

Both interfaces will use the same service layer and repositories. Business rules will be implemented in the service layer rather than duplicated in the console and web controllers.

```text
                    Event Management System
                              |
              +---------------+---------------+
              |                               |
        Console Interface                Web Interface
              |                               |
       Console Controller              Servlet Controller
              |                               |
              +---------------+---------------+
                              |
                         Service Layer
                              |
                       Repository Layer
                              |
                         JDBC Layer
                              |
                         PostgreSQL
```

### Main Layers

| Layer | Responsibility |
|---|---|
| Model | Represents application entities and domain objects |
| View | Displays information through the console or web pages |
| Controller | Handles user input and application requests |
| Service | Contains business logic and validation |
| Repository | Handles database operations |
| JDBC | Establishes database connectivity and executes SQL queries |

## ✨ Planned Features

### 1. Participant Management

- Register individual participants.
- Register organizations.
- Register organization representatives.
- View participant details.
- Update participant information.

### 2. Event Management

- Create new events.
- Update event information.
- View event details.
- Set event date, time, location, and capacity.
- View upcoming events.

### 3. Invitation Management

- Invite participants to events.
- Prevent duplicate invitations.
- Track invitation status.
- Allow invitation status updates.

Invitation statuses:

- `PENDING`
- `ACCEPTED`
- `DECLINED`

### 4. Attendance Management

- Display participants invited to an event.
- Display accepted participants.
- View events associated with a participant.
- Prevent accepted participants from exceeding event capacity.

### 5. Console Interface

The console interface will provide a menu-driven way to manage the application.

Planned operations include:

- Participant registration.
- Organization management.
- Event creation and management.
- Sending invitations.
- Updating invitation status.
- Viewing upcoming events.
- Viewing attendance lists.

### 6. Web Interface

The web application will provide browser-based access to the same functionality.

Planned pages include:

- Dashboard.
- Participant management.
- Organization management.
- Event management.
- Invitation management.
- Attendance lists.

Both interfaces will use the same service layer and PostgreSQL database.

## 📋 Business Rules

- An event must have a valid title, description, date, time, location, and capacity.
- The event end date and time must be later than the start date and time.
- Event capacity must be greater than zero.
- A participant cannot receive duplicate invitations for the same event.
- Only accepted invitations count towards event capacity.
- Accepted participants must never exceed the event capacity.
- Invitation acceptance must validate available capacity before updating the status.
- A participant cannot accept an invitation after the event has started.
- Event capacity cannot be reduced below the current number of accepted participants.
- Invitation response changes must be rejected after the event has started.

## 🗄️ Database Design

The application will use PostgreSQL for persistent data storage.

Planned database tables:

| Table | Description |
|---|---|
| `organizations` | Stores organization details |
| `participants` | Stores individual participants and organization representatives |
| `events` | Stores event information |
| `invitations` | Stores invitations and their statuses |

### Database Operations

- Create, read, update, and delete records where appropriate.
- Use JDBC for database connectivity.
- Use `PreparedStatement` for SQL queries.
- Handle database exceptions.
- Use transactions when updating invitation status and validating event capacity.

## 🧠 Java Concepts to Practise

### Object-Oriented Programming

- Encapsulation
- Inheritance
- Abstraction
- Polymorphism
- Interfaces
- Method overloading and overriding
- Object relationships

### Core Java

- Classes and objects
- Constructors
- Access modifiers
- Enums
- Exception handling
- Collections Framework
- ArrayList, List, Map, and Set
- Generics

### Functional Programming

- Lambda expressions
- Stream API
- Filtering and sorting
- Mapping and collecting
- Optional

### Database Programming

- SQL queries
- DDL and DML
- Primary and foreign keys
- Joins
- Constraints
- JDBC
- Transactions

## 🧪 Testing Strategy

JUnit 5 will be used to test application functionality.

Planned test coverage:

- Participant registration and validation.
- Organization and representative management.
- Event creation and validation.
- Invitation creation.
- Duplicate invitation prevention.
- Invitation status updates.
- Event capacity validation.
- Upcoming event filtering.
- Attendance list generation.
- Repository and database operations.
- Console and web application flows.

Integration tests will verify communication between the application and PostgreSQL.

## 🔄 Development Workflow

The project will use Git and GitHub for version control.

Planned branch structure:

```text
main
 ├── feature/participant-management
 ├── feature/organization-management
 ├── feature/event-management
 ├── feature/invitation-management
 ├── feature/console-interface
 ├── feature/web-interface
 ├── feature/database-integration
 └── fix/...
```

Development practices:

- Create feature branches for new functionality.
- Make small, meaningful commits.
- Raise pull requests for changes.
- Review code before merging.
- Resolve merge conflicts carefully.
- Keep the main branch stable.

## ⚙️ Continuous Integration

GitHub Actions will automate the Maven build and test process.

The workflow will run when:

- Changes are pushed to `main`.
- Changes are pushed to `feature/**` branches.
- Changes are pushed to `fix/**` branches.
- Pull requests are created against `main`.
- The workflow is manually triggered.

The build will execute:

```bash
mvn --batch-mode --no-transfer-progress clean verify
```

The generated web application WAR file will be uploaded as a GitHub Actions artifact.

## 📁 Planned Project Structure

```text
event-management-system/
│
├── .github/
│   └── workflows/
│       └── maven-build.yml
│
├── docs/
│   ├── PROJECT_OVERVIEW.md
│   ├── REQUIREMENTS.md
│   ├── APP_FLOWCHART.md
│   ├── UML_DOMAIN_MODEL.md
│   ├── DATABASE_DESIGN.md
│   ├── IMPLEMENTATION_PLAN.md
│   ├── PROJECT_CHECKLIST.md
│   ├── TEST_PLAN.md
│   ├── PROJECT_COMPLETION_REPORT_TEMPLATE.md
│   └── PROJECT_DOCUMENTATION_CHECKLIST.md
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── se/lexicon/eventmanagement/
│   │   │       ├── model/
│   │   │       ├── controller/
│   │   │       │   ├── console/
│   │   │       │   └── web/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       │   └── jdbc/
│   │   │       ├── exception/
│   │   │       ├── config/
│   │   │       └── console/
│   │   │
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── views/
│   │       ├── css/
│   │       └── index.jsp
│   │
│   └── test/
│       └── java/
│
├── pom.xml
└── README.md
```

This is the planned structure. Package names and directories may be adjusted as implementation progresses.

## 🚀 Implementation Plan

The project will be developed in phases:

1. Finalize requirements and application design.
2. Set up the GitHub repository and Maven project.
3. Configure GitHub Actions.
4. Design and create the PostgreSQL database.
5. Establish JDBC connectivity.
6. Implement the domain model.
7. Implement repository and database operations.
8. Implement the service layer and business rules.
9. Develop the console interface.
10. Develop the web interface using Servlets and JSP.
11. Integrate both interfaces with the shared service layer.
12. Implement exception handling and validation.
13. Apply Java Collections, Lambda Expressions, and Stream API.
14. Write and execute unit and integration tests.
15. Deploy and verify the web application using Tomcat.
16. Complete documentation and the project report.

## 🚫 Out of Scope for the First Version

The following features are not planned for the initial implementation:

- User authentication and role-based authorization.
- Email and SMS notifications.
- Online payments.
- Ticket purchasing.
- QR-code-based attendance.
- Waiting lists.
- Recurring events.
- Mobile application.
- REST API.

**Security limitation:** The first version is intended for local development or a trusted demonstration environment. It must not be exposed as a public staff-management application until authentication, authorization, and related security controls are implemented.

## 📚 Project Documentation

Additional documentation will be maintained in the `docs/` directory.

| Document | Purpose |
|---|---|
| `PROJECT_OVERVIEW.md` | Project background and objectives |
| `REQUIREMENTS.md` | Functional and non-functional requirements |
| `APP_FLOWCHART.md` | Application workflows |
| `UML_DOMAIN_MODEL.md` | Domain model and class relationships |
| `DATABASE_DESIGN.md` | Database tables and relationships |
| `IMPLEMENTATION_PLAN.md` | Development phases |
| `PROJECT_CHECKLIST.md` | Task tracking |
| `TEST_PLAN.md` | Testing scenarios |
| `PROJECT_COMPLETION_REPORT_TEMPLATE.md` | Final project report |
| `PROJECT_DOCUMENTATION_CHECKLIST.md` | Documentation and delivery review |

## 🎓 Expected Learning Outcomes

By completing this project, the goal is to gain practical experience in:

- Designing a Java application using OOP principles.
- Applying MVC and layered architecture.
- Building console-based and web-based interfaces.
- Working with PostgreSQL and JDBC.
- Implementing database operations and transactions.
- Using Java Collections, Lambda Expressions, and Stream API.
- Writing unit and integration tests.
- Managing application errors and exceptions.
- Using Maven, Git, GitHub, and GitHub Actions.
- Understanding how multiple interfaces can share the same business logic.

---

**Project Status:** 📌 Planning and Design

**GitHub Account:** [Padmaqaauto](https://github.com/Padmaqaauto)

**Language:** Java
