
# 🗺️ Implementation Plan — Event Management System

## 1. Purpose

This document defines the planned development phases for the Event Management System.

The implementation will progress from project setup and database design to the shared business logic, console interface, web interface, and testing.

The application will be built incrementally. Each phase should be reviewed and tested before moving to the next major phase.

## 2. Development Principles

- Start with a working project structure.
- Implement and test one feature at a time.
- Keep business logic in the service layer.
- Keep database access in repository classes.
- Avoid duplicating logic between the console and web interfaces.
- Use Git feature branches and small commits.
- Add tests alongside implementation.
- Update documentation when requirements or design decisions change.

## 3. Phase 1 — Requirements and Design

### Objectives

Finalize the project requirements and agree on the application architecture.

### Tasks

- [x] Review the project scenario.
- [x] Confirm the first-version scope.
- [x] Finalize functional requirements.
- [x] Finalize non-functional requirements.
- [x] Review the application flowcharts.
- [x] Review the domain model.
- [x] Review the database design.
- [x] Confirm the business rules.
- [x] Confirm the console and web interfaces will share services and repositories.

### Expected Deliverables

- Project overview
- Requirements document
- Application flowchart
- UML domain model
- Database design

## 4. Phase 2 — GitHub and Maven Setup

### Objectives

Create the project repository and establish the build configuration.

### Tasks

- [x] Create the GitHub repository.
- [x] Add the README.
- [x] Add the planning documentation.
- [x] Add `.gitignore`.
- [x] Create the Maven project.
- [x] Set Java compiler release to 25.
- [ ] Configure WAR packaging.
- [ ] Add required dependencies.
- [ ] Configure JUnit 5.
- [ ] Create the initial package structure.
- [x] Add the GitHub Actions workflow.
- [x] Verify the initial Maven build.

### Expected Deliverables

- GitHub repository
- Maven `pom.xml`
- Project package structure
- GitHub Actions workflow

## 5. Phase 3 — Database Setup

### Objectives

Create the PostgreSQL database and tables.

### Tasks

- [ ] Create the `event_management` database.
- [ ] Create the `organizations` table.
- [ ] Create the `participants` table.
- [ ] Create the `events` table.
- [ ] Create the `invitations` table.
- [ ] Add primary keys.
- [ ] Add foreign keys.
- [ ] Add unique constraints.
- [ ] Add check constraints.
- [ ] Add useful indexes.
- [ ] Verify table relationships.
- [ ] Insert sample records for development.
- [ ] Test the planned SQL queries.

### Expected Deliverables

- Database creation instructions
- SQL schema
- Sample development data
- Verified database relationships

## 6. Phase 4 — Database Connectivity

### Objectives

Establish database connectivity using JDBC.

### Tasks

- [ ] Add the PostgreSQL JDBC driver.
- [ ] Create database configuration.
- [ ] Keep credentials outside source control.
- [ ] Establish a database connection.
- [ ] Test connection handling.
- [ ] Handle SQL exceptions.
- [ ] Define how connections and resources will be closed.
- [ ] Verify the application can connect to PostgreSQL.

### Expected Deliverables

- Database configuration
- JDBC connection management
- Successful connection test

## 7. Phase 5 — Domain Model

### Objectives

Create the Java domain model based on the approved UML design.

### Tasks

- [ ] Create the abstract `Participant` model.
- [ ] Create `IndividualParticipant`.
- [ ] Create `OrganizationRepresentative`.
- [ ] Create `Organization`.
- [ ] Create `Event`.
- [ ] Create `Invitation`.
- [ ] Create `InvitationStatus` enum.
- [ ] Apply encapsulation.
- [ ] Implement constructors and accessors.
- [ ] Add appropriate validation.
- [ ] Review inheritance and relationships.

### Expected Deliverables

- Domain model classes
- Enum definitions
- Model-level tests where appropriate

## 8. Phase 6 — Repository Layer

### Objectives

Implement persistence operations separately from business logic.

### Tasks

- [ ] Define repository interfaces.
- [ ] Implement JDBC organization repository.
- [ ] Implement JDBC participant repository.
- [ ] Implement JDBC event repository.
- [ ] Implement JDBC invitation repository.
- [ ] Implement CRUD operations.
- [ ] Implement relationship queries.
- [ ] Implement upcoming event queries.
- [ ] Implement attendance queries.
- [ ] Handle SQL exceptions.
- [ ] Use `PreparedStatement`.
- [ ] Test repository operations against PostgreSQL.

### Expected Deliverables

- Repository interfaces
- JDBC repository implementations
- Repository integration tests

## 9. Phase 7 — Service Layer

### Objectives

Implement application business rules independently of the user interfaces.

### Tasks

- [ ] Implement participant service.
- [ ] Implement organization service.
- [ ] Implement event service.
- [ ] Implement invitation service.
- [ ] Validate participant data.
- [ ] Validate event data.
- [ ] Prevent duplicate invitations.
- [ ] Validate invitation status changes.
- [ ] Implement transactional invitation acceptance.
- [ ] Validate event capacity updates.
- [ ] Calculate available places.
- [ ] Implement upcoming event filtering and sorting.
- [ ] Add meaningful application exceptions.
- [ ] Write unit tests for business rules.

### Expected Deliverables

- Service classes
- Application validation
- Business rule tests

## 10. Phase 8 — Console Interface

### Objectives

Build a menu-driven console application using the shared service layer.

### Tasks

- [ ] Create the console application entry point.
- [ ] Create the main menu.
- [ ] Create participant management menus.
- [ ] Create organization management menus.
- [ ] Create event management menus.
- [ ] Create invitation management menus.
- [ ] Create attendance views.
- [ ] Validate console input.
- [ ] Display success and error messages.
- [ ] Handle recoverable errors without terminating the application.
- [ ] Test complete console workflows.

### Expected Deliverables

- Working console application
- Menu navigation
- Console workflow tests

## 11. Phase 9 — Web Interface

### Objectives

Build the web application using Java Servlets and JSP.

### Tasks

- [ ] Configure Jakarta Servlet dependencies.
- [ ] Configure the web application for Tomcat 10.1.
- [ ] Create servlet controllers.
- [ ] Create JSP views.
- [ ] Create the dashboard.
- [ ] Create participant pages.
- [ ] Create organization pages.
- [ ] Create event pages.
- [ ] Create invitation pages.
- [ ] Create attendance pages.
- [ ] Add HTML forms.
- [ ] Add server-side validation.
- [ ] Display validation and application errors.
- [ ] Use POST requests for data-changing actions.
- [ ] Keep JSP files under `WEB-INF/views`.
- [ ] Test web request and response flows.

### Expected Deliverables

- Deployable WAR application
- Servlet controllers
- JSP pages
- Web interface tests

## 12. Phase 10 — Shared Interface Integration

### Objectives

Verify that both interfaces use the same business logic and data.

### Tasks

- [ ] Verify console operations use shared services.
- [ ] Verify web operations use shared services.
- [ ] Create an event through one interface.
- [ ] Verify the event through the other interface.
- [ ] Create an invitation through one interface.
- [ ] Verify the invitation through the other interface.
- [ ] Update an invitation response.
- [ ] Verify capacity and attendance information in both interfaces.
- [ ] Confirm that no business rules are duplicated.

### Expected Deliverables

- Cross-interface integration tests
- Verified shared data and business logic

## 13. Phase 11 — Java Collections, Lambdas, and Streams

### Objectives

Apply Java collection and functional programming concepts in appropriate parts of the application.

### Tasks

- [ ] Use collections for handling groups of domain objects.
- [ ] Filter upcoming events.
- [ ] Sort events by start date and time.
- [ ] Filter invitations by status.
- [ ] Group or count invitations where appropriate.
- [ ] Calculate available places.
- [ ] Use lambdas and method references where they improve readability.
- [ ] Use Optional appropriately for values that may be absent.
- [ ] Avoid using streams when a simple loop is clearer.

### Expected Deliverables

- Stream-based filtering and sorting where appropriate
- Readable collection handling

## 14. Phase 12 — Testing

### Objectives

Verify the application at unit, repository, integration, and interface levels.

### Tasks

- [ ] Write participant service tests.
- [ ] Write event service tests.
- [ ] Write invitation service tests.
- [ ] Test duplicate invitation prevention.
- [ ] Test capacity validation.
- [ ] Test transaction behaviour.
- [ ] Write repository integration tests.
- [ ] Test console workflows.
- [ ] Test web workflows.
- [ ] Test shared data between interfaces.
- [ ] Review test coverage and failure reports.
- [ ] Fix defects and rerun tests.

### Expected Deliverables

- Unit tests
- Repository integration tests
- Console and web workflow tests
- Test execution results

## 15. Phase 13 — Deployment and Delivery

### Objectives

Verify the final build and prepare the application for demonstration.

### Tasks

- [ ] Run `mvn clean verify`.
- [ ] Verify GitHub Actions passes.
- [ ] Build the WAR file.
- [ ] Deploy the WAR file to Tomcat.
- [ ] Verify web application startup.
- [ ] Run console application using the Maven project classpath.
- [ ] Verify both interfaces connect to PostgreSQL.
- [ ] Verify the README and documentation.
- [ ] Prepare sample data.
- [ ] Complete the project report.

### Expected Deliverables

- Successful Maven build
- WAR artifact
- Working console application
- Deployed web application
- Completed documentation
- Project completion report

## 16. Important Packaging Note

The project is planned as a Maven WAR project because it contains a deployable web application.

A WAR file is intended for deployment to a servlet container such as Tomcat. It is not automatically an independently executable console application.

The console entry point should therefore be run separately using the project's compiled classes and dependencies, for example through a configured Maven execution goal.

The console application and web application will still share the same application classes and database configuration.

If the single-project packaging becomes difficult to maintain, a multi-module Maven structure can be considered later. It is not required for the initial implementation.

## 17. Completion Criteria

The project is ready for final demonstration when:

- Both interfaces work.
- Both interfaces use the same service and repository layers.
- PostgreSQL persistence works.
- All defined business rules are enforced.
- The key automated tests pass.
- The WAR deploys successfully to Tomcat.
- The console application runs independently.
- GitHub Actions builds and tests the project successfully.
- Documentation is complete.

---

**Document Status:** Implementation Planning
