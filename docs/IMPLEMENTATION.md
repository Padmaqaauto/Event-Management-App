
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

# 📌 Day 1 – November 26, 2026 (Yesterday)
## ✅ Phase 1 — Requirements and Design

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

## ✅ Phase 2 — GitHub and Maven Setup

### Objectives

Create the project repository and establish the build configuration.

### Tasks

- [x] Create the GitHub repository.
- [x] Add the README.
- [x] Add the planning documentation.
- [x] Add `.gitignore`.
- [x] Create the Maven project.
- [x] Set Java compiler release to 25.
- [x] Configure JAR packaging.
- [x] Add required dependencies.
- [x] Configure JUnit 5.
- [x] Create the initial package structure.
- [x] Add the GitHub Actions workflow.
- [x] Verify the initial Maven build.

### Expected Deliverables

- GitHub repository
- Maven `pom.xml`
- Project package structure
- GitHub Actions workflow


# 🚀 Development Plan

## 📅 Day 2 – Friday, November 27, 2026

### 🏗️ Phase 3 – Application Foundation and Event Management

**Objective:** Establish database connectivity and implement the first business feature.

#### Tasks

- [ ] Verify Spring Boot application startup.
- [ ] Configure PostgreSQL database connection.
- [ ] Configure `application.properties`.
- [ ] Verify JDBC connectivity using JdbcTemplate.
- [ ] Create the initial database schema.
- [ ] Implement the Event domain model.
- [ ] Add event validation rules.
- [ ] Define EventRepository interface.
- [ ] Implement JdbcEventRepository.
- [ ] Implement basic EventService operations.

**Expected Deliverable:**

- Successful database connection.
- Event model and validation.
- Event creation and retrieval functionality.

---

## 📅 Day 3 – Monday, November 30, 2026

### 🧪 Phase 4 – Event Management Testing and Completion

**Objective:** Complete and test the Event Management feature.

#### Tasks

- [ ] Implement event update functionality.
- [ ] Implement event deletion functionality.
- [ ] Implement upcoming event retrieval.
- [ ] Add sorting and filtering using Streams and Lambdas.
- [ ] Create EventTest using JUnit 5.
- [ ] Create EventServiceTest using Mockito.
- [ ] Create JdbcEventRepositoryTest.
- [ ] Implement custom exceptions for invalid events and missing events.
- [ ] Verify database operations.
- [ ] Commit completed Event Management functionality to Git.

**Expected Deliverable:**

A fully functional and tested Event Management module.

---

## 📅 Day 4 – Tuesday, December 1, 2026

### 👥 Phase 5 – Participant Management

**Objective:** Implement participant registration and object-oriented relationships.

#### Tasks

- [ ] Implement abstract Participant class.
- [ ] Implement IndividualParticipant class.
- [ ] Implement OrganizationParticipant class.
- [ ] Demonstrate inheritance and polymorphism.
- [ ] Create participants database table.
- [ ] Implement ParticipantRepository.
- [ ] Implement JdbcParticipantRepository.
- [ ] Implement ParticipantService.
- [ ] Add participant validation.
- [ ] Create JUnit tests for participant registration and retrieval.

**Expected Deliverable:**

Participant registration and retrieval for individuals and organizations.

---

## 📅 Day 5 – Wednesday, December 2, 2026

### ✉️ Phase 6 – Event Invitation Management

**Objective:** Connect participants with events through invitations.

#### Tasks

- [ ] Implement Invitation domain model.
- [ ] Implement InvitationStatus enum.
- [ ] Define PENDING, ACCEPTED and DECLINED statuses.
- [ ] Create invitations database table.
- [ ] Establish relationships between events and participants.
- [ ] Implement InvitationRepository.
- [ ] Implement JdbcInvitationRepository.
- [ ] Implement InvitationService.
- [ ] Prevent duplicate invitations.
- [ ] Add DuplicateInvitationException.
- [ ] Write JUnit tests for invitation creation.

**Expected Deliverable:**

Participants can be invited to events, with duplicate invitations prevented.

---

## 📅 Day 6 – Thursday, December 3, 2026

### 📊 Phase 7 – Invitation Status and Capacity Management

**Objective:** Implement invitation responses and event capacity rules.

#### Tasks

- [ ] Implement invitation acceptance.
- [ ] Implement invitation decline.
- [ ] Validate invitation status transitions.
- [ ] Calculate accepted participant count.
- [ ] Implement available spots calculation.
- [ ] Prevent event overbooking.
- [ ] Add EventCapacityExceededException.
- [ ] Implement transactional database operations.
- [ ] Write JUnit tests for invitation status changes.
- [ ] Test capacity restrictions and boundary scenarios.

**Expected Deliverable:**

A complete invitation workflow with reliable capacity management.

---

## 📅 Day 7 – Friday, December 4, 2026

### 🖥️ Phase 8 – Application Integration and Console Implementation

**Objective:** Integrate the completed business features into the console application.

#### Tasks

- [ ] Implement the main console menu.
- [ ] Integrate EventService.
- [ ] Integrate ParticipantService.
- [ ] Integrate InvitationService.
- [ ] Implement event listing.
- [ ] Implement participant listing.
- [ ] Implement invitation management.
- [ ] Implement attendance list.
- [ ] Implement participant-specific event views.
- [ ] Handle application exceptions in the console.
- [ ] Run end-to-end console workflows.
- [ ] Execute `mvn clean verify`.
- [ ] Review Git commits and update documentation.

**Expected Deliverable:**

A working console-based Event Management Application with integrated business features and passing tests.

---

# 🌐 Next Development Phase – Browser-Based Application

To be started after the December 4 milestone.

### Spring Boot MVC and Thymeleaf

- [ ] Implement HomeController.
- [ ] Implement EventController.
- [ ] Implement ParticipantController.
- [ ] Implement InvitationController.
- [ ] Create Thymeleaf templates.
- [ ] Implement event creation forms.
- [ ] Implement participant registration forms.
- [ ] Implement invitation management pages.
- [ ] Display attendance and upcoming events.
- [ ] Add browser-level validation and error handling.
- [ ] Test controllers using MockMvc.

**Architecture:** Reuse the existing service and repository layers. Avoid duplicating business logic in the web controllers.

---

# 🏛️ Technical Architecture

```text
ManagementApp
      |
      +----------------------+
      |                      |
      v                      v
Console Interface       Web Interface
      |                      |
      v                      v
ConsoleMenu             Spring MVC
                             |
                             v
                       Thymeleaf Views
      |                      |
      +----------+-----------+
                 |
                 v
           Service Layer
                 |
       +---------+----------+
       |         |          |
       v         v          v
   EventService ParticipantService InvitationService
       |         |          |
       +---------+----------+
                 |
                 v
           Repository Layer
                 |
                 v
             JDBC
                 |
                 v
           PostgreSQL
```

---

# 🧪 Testing Strategy

| Testing Level | Framework / Approach |
|---|---|
| Domain model testing | JUnit 5 |
| Service unit testing | JUnit 5 + Mockito |
| Repository testing | JUnit 5 + PostgreSQL |
| Controller testing | Spring MockMvc |
| Application integration | End-to-end workflows |
| Build verification | Maven |

---

# 🌿 Git and Version Control Strategy

- Create separate feature branches for major implementation stages.
- Make small, meaningful commits.
- Use descriptive commit messages.
- Merge completed feature branches into `main` after verification.

### Suggested Branches

```text
main
 ├── feature/database-setup
 ├── feature/event-management
 ├── feature/participant-management
 ├── feature/invitation-management
 ├── feature/invitation-status
 └── feature/console-integration
```

### Example Commit Messages

```text
chore: configure Spring Boot Maven project
feat: implement event domain model
feat: add JDBC event repository
feat: implement event service
test: add event service unit tests
feat: implement participant registration
feat: add invitation management
fix: prevent event overbooking
feat: integrate console menu
```

---

# 🎯 Milestone Summary

| Date | Milestone | Expected Status |
|---|---|---|
| Nov 26 | Phase 1 – Project setup | ✅ Completed |
| Nov 26 | Phase 2 – Architecture and configuration | ✅ Initial setup completed |
| Nov 27 | Database and Event Management | 🔄 Planned |
| Nov 30 | Event Management testing | ⏳ Planned |
| Dec 1 | Participant Management | ⏳ Planned |
| Dec 2 | Invitation Management | ⏳ Planned |
| Dec 3 | Status and Capacity Management | ⏳ Planned |
| Dec 4 | Console Integration and Verification | ⏳ Planned |
| After Dec 4 | Browser-based implementation | 📌 Upcoming |

---

## 💡 Development Principles

1. Follow object-oriented programming principles.
2. Maintain separation of concerns between domain, repository, service and presentation layers.
3. Use JDBC for database interactions.
4. Use JUnit 5 and Mockito for automated testing.
5. Apply exception handling for invalid operations and business rule violations.
6. Use Java Collections, Streams and Lambdas where appropriate.
7. Keep console and browser interfaces independent while sharing business logic.
8. Complete and test each feature before starting the next one.

---

**🏁 Target for December 4, 2026:** Complete the core Event Management, Participant Management and Invitation Management features, integrate them into the console application, and verify the implementation through automated tests.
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
