
# 📘 Project Overview — Event Management System

## 1. Introduction

The Event Management System is a Java application designed to help a community center organize and manage workshops, meetups, training sessions, and other events.

The application will allow staff to register participants, manage organizations, create events, send invitations, and track participant responses.

The system will provide two interfaces:

- **Console Application:** A menu-driven interface for managing the application through the terminal.
- **Web Application:** A browser-based interface developed using Java Servlets and JSP.

Both interfaces will use the same business logic, service layer, repository layer, and PostgreSQL database.

## 2. Background and Problem Statement

Community centers organize different types of events and need to manage event information and participant attendance.

Managing event details, invitations, responses, and attendance manually can become difficult, particularly when events have limited capacity.

The system will provide a central application for managing these activities and validating important business rules.

## 3. Project Goals

The main goals are to:

1. Create and manage community events.
2. Register individual participants.
3. Register organizations and their representatives.
4. Invite participants to events.
5. Track invitation responses.
6. Prevent duplicate invitations.
7. Prevent accepted attendance from exceeding event capacity.
8. Display upcoming events and attendance information.
9. Store application data in PostgreSQL.
10. Provide both console and web interfaces.

## 4. Intended Users

### 4.1 Community Center Staff

Staff members are the primary users of the application.

They will be able to:

- Register participants.
- Register organizations.
- Create and update events.
- Invite participants.
- View invitation responses.
- Review accepted participants.
- View upcoming events.

### 4.2 Individual Participants

An individual participant is a person registered directly in the system.

### 4.3 Organization Representatives

An organization representative is a person registered on behalf of an organization.

An organization can have multiple representatives.

In the first version, participants are records managed by staff. A self-service participant login is not included.

## 5. Application Interfaces

### 5.1 Console Application

The console application will provide a menu-driven interface.

Users will select operations through numbered menu options and enter the required information.

The console interface will communicate with the shared service layer.

### 5.2 Web Application

The web application will provide browser-based access.

It will use:

- Java Servlets for request handling.
- JSP for rendering dynamic pages.
- HTML and CSS for page structure and styling.
- The shared service layer for business operations.

JSP pages will be stored under `WEB-INF/views` and accessed through servlet controllers.

### 5.3 Shared Application Logic

The console and web interfaces must not contain separate implementations of the business rules.

Both interfaces will call the same service classes. The service layer will use repositories to access PostgreSQL.

## 6. Project Scope

### Included in the First Version

- Individual participant registration.
- Organization registration.
- Organization representative registration.
- Event creation and updates.
- Invitation creation.
- Invitation status management.
- Duplicate invitation prevention.
- Event capacity validation.
- Upcoming event listing.
- Participant invitation listing.
- Event attendance listing.
- PostgreSQL database storage.
- JDBC database access.
- Console interface.
- Web interface.
- Unit and integration testing.

### Excluded from the First Version

- User authentication.
- Role-based access control.
- Email and SMS notifications.
- Payment processing.
- Ticket sales.
- QR-code attendance.
- Waiting lists.
- Recurring events.
- Mobile application.
- REST API.

The application should remain in a local or trusted demonstration environment until authentication and authorization are implemented.

## 7. Proposed Technology Stack

| Area | Technology |
|---|---|
| Programming language | Java 25 |
| Build tool | Maven |
| Database | PostgreSQL |
| Database connectivity | JDBC |
| Web request handling | Jakarta Servlets |
| Web page rendering | JSP |
| Web server | Apache Tomcat 10.1 |
| Frontend | HTML and CSS |
| Testing | JUnit 5 |
| Version control | Git and GitHub |
| CI | GitHub Actions |

## 8. Proposed Architecture

The application will use MVC principles with a layered design.

```text
                 User
                  |
        +---------+---------+
        |                   |
   Console View          Web View
        |                   |
Console Controller    Servlet Controller
        |                   |
        +---------+---------+
                  |
             Service Layer
                  |
           Repository Layer
                  |
             JDBC Access
                  |
             PostgreSQL
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Model | Represents participants, organizations, events, and invitations |
| View | Displays data and collects user input |
| Controller | Coordinates input and application requests |
| Service | Applies business rules and validation |
| Repository | Performs database operations |
| JDBC | Manages SQL execution and database connections |

## 9. Important Business Rules

- Every event must have a valid title, description, start date/time, end date/time, location, and capacity.
- The event end date/time must be later than its start date/time.
- Event capacity must be a positive number.
- A participant can receive only one invitation for a given event.
- Only accepted invitations count towards event capacity.
- The number of accepted invitations must never exceed event capacity.
- Invitation acceptance must be validated and updated in a database transaction.
- Invitations cannot be accepted after the event has started.
- Invitation responses cannot be changed after the event has started.
- Event capacity cannot be reduced below the number of accepted participants.

## 10. Expected Outcomes

At the end of the project, the application should:

- Run as a console application.
- Deploy as a web application on Tomcat.
- Use the same PostgreSQL database through both interfaces.
- Share business logic between both interfaces.
- Enforce the defined event and invitation rules.
- Include automated tests.
- Build successfully through Maven and GitHub Actions.
- Include complete project and technical documentation.

## 11. Learning Objectives

This project will provide practical experience with:

- Java fundamentals and advanced language features.
- Object-Oriented Programming.
- Inheritance, interfaces, abstraction, and polymorphism.
- Collections and generics.
- Lambda expressions and Stream API.
- Exception handling.
- MVC and layered architecture.
- Servlets and JSP.
- PostgreSQL and SQL.
- JDBC and transaction management.
- JUnit testing.
- Maven and GitHub Actions.

---

**Project Status:** Planning and Design
