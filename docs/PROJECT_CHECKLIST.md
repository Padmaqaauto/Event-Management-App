
# ✅ Project Checklist — Event Management System

Use this checklist to track implementation progress.

## 1. Requirements and Design

- [x] Review project scenario.
- [x] Confirm the project scope.
- [x] Finalize functional requirements.
- [x] Finalize non-functional requirements.
- [x] Confirm business rules.
- [x] Review application flowchart.
- [x] Review UML domain model.
- [x] Review database design.
- [x] Confirm the shared service layer approach.
- [x] Confirm console and web responsibilities.

## 2. Repository and Maven Setup

- [x] Create GitHub repository.
- [x] Add `README.md`.
- [x] Add `docs/` directory.
- [x] Add project overview.
- [x] Add requirements document.
- [x] Add application flowchart.
- [x] Add UML domain model.
- [x] Add database design.
- [x] Add implementation plan.
- [x] Add this checklist.
- [x] Add test plan.
- [ ] Add completion report template.
- [x] Add documentation checklist.
- [x] Add `.gitignore`.
- [x] Create Maven project.
- [x] Configure Java 25.
- [x] Configure Maven JAR packaging.
- [x] Add required dependencies.
- [x] Configure JUnit 5.
- [x] Create initial package structure.
- [x] Add GitHub Actions workflow.
- [x] Verify initial build.

## 3. Database Setup

- [ ] Create PostgreSQL database `event_management`.
- [ ] Create `organizations` table.
- [ ] Create `participants` table.
- [ ] Create `events` table.
- [ ] Create `invitations` table.
- [ ] Add primary keys.
- [ ] Add foreign keys.
- [ ] Add unique constraints.
- [ ] Add check constraints.
- [ ] Add indexes.
- [ ] Verify table relationships.
- [ ] Add development sample data.
- [ ] Test important SQL queries.

## 4. JDBC Configuration

- [ ] Add PostgreSQL JDBC dependency.
- [ ] Configure database URL.
- [ ] Configure database username.
- [ ] Configure database password outside source control.
- [ ] Implement connection management.
- [ ] Test a database connection.
- [ ] Handle SQL exceptions.
- [ ] Verify resources are closed correctly.

## 5. Domain Model

- [ ] Create abstract `Participant`.
- [ ] Create `IndividualParticipant`.
- [ ] Create `OrganizationRepresentative`.
- [ ] Create `Organization`.
- [ ] Create `Event`.
- [ ] Create `Invitation`.
- [ ] Create `InvitationStatus` enum.
- [ ] Apply encapsulation.
- [ ] Implement constructors and accessors.
- [ ] Validate important model data.
- [ ] Review inheritance and relationships.

## 6. Repository Layer

- [ ] Define repository interfaces.
- [ ] Implement organization repository.
- [ ] Implement participant repository.
- [ ] Implement event repository.
- [ ] Implement invitation repository.
- [ ] Implement create operations.
- [ ] Implement read operations.
- [ ] Implement update operations.
- [ ] Implement delete operations where permitted.
- [ ] Implement event invitation queries.
- [ ] Implement participant event queries.
- [ ] Implement upcoming event queries.
- [ ] Implement accepted participant queries.
- [ ] Use `PreparedStatement`.
- [ ] Handle database errors.
- [ ] Write repository integration tests.

## 7. Service Layer

- [ ] Implement organization service.
- [ ] Implement participant service.
- [ ] Implement event service.
- [ ] Implement invitation service.
- [ ] Validate required participant fields.
- [ ] Validate participant types.
- [ ] Validate organization relationships.
- [ ] Validate event fields.
- [ ] Validate event date/time range.
- [ ] Validate event capacity.
- [ ] Prevent duplicate invitations.
- [ ] Validate invitation status.
- [ ] Validate invitation response timing.
- [ ] Validate invitation acceptance capacity.
- [ ] Implement transactional acceptance.
- [ ] Validate event capacity changes.
- [ ] Calculate available places.
- [ ] Add application exceptions.
- [ ] Write service unit tests.

## 8. Console Interface

- [ ] Create console application entry point.
- [ ] Create main menu.
- [ ] Create participant management menu.
- [ ] Create organization management menu.
- [ ] Create event management menu.
- [ ] Create invitation management menu.
- [ ] Create attendance menu.
- [ ] Implement menu navigation.
- [ ] Validate console input.
- [ ] Display useful error messages.
- [ ] Handle recoverable errors.
- [ ] Test complete console workflows.

## 9. Web Interface

- [ ] Configure Jakarta Servlet dependencies.
- [ ] Configure Tomcat 10.1 compatibility.
- [ ] Create servlet controllers.
- [ ] Create JSP views.
- [ ] Store JSP views under `WEB-INF/views`.
- [ ] Create dashboard page.
- [ ] Create participant pages.
- [ ] Create organization pages.
- [ ] Create event pages.
- [ ] Create invitation pages.
- [ ] Create attendance page.
- [ ] Create HTML forms.
- [ ] Add server-side validation.
- [ ] Display validation errors.
- [ ] Use POST for data-changing operations.
- [ ] Verify servlet-to-service integration.
- [ ] Test web application deployment.

## 10. Shared Interface Integration

- [ ] Verify console uses the shared services.
- [ ] Verify web controllers use the shared services.
- [ ] Verify both interfaces use the same repositories.
- [ ] Create an event through the console and view it on the web.
- [ ] Create an event through the web and view it in the console.
- [ ] Create an invitation through one interface and view it through the other.
- [ ] Update invitation status and verify the result in both interfaces.
- [ ] Verify accepted participant counts in both interfaces.
- [ ] Confirm business rules are not duplicated.

## 11. Collections, Lambdas, and Streams

- [ ] Use appropriate Java collections.
- [ ] Filter upcoming events.
- [ ] Sort events by date and time.
- [ ] Filter invitations by status.
- [ ] Count accepted invitations.
- [ ] Calculate available places.
- [ ] Use lambda expressions where appropriate.
- [ ] Use method references where appropriate.
- [ ] Use Optional appropriately.
- [ ] Review stream readability.

## 12. Testing

- [ ] Test individual participant registration.
- [ ] Test organization registration.
- [ ] Test representative registration.
- [ ] Test invalid participant data.
- [ ] Test event creation.
- [ ] Test invalid event date/time.
- [ ] Test invalid event capacity.
- [ ] Test event updates.
- [ ] Test duplicate invitation prevention.
- [ ] Test invitation status changes.
- [ ] Test acceptance when capacity is available.
- [ ] Test rejection when capacity is full.
- [ ] Test invitation response after event start.
- [ ] Test capacity reduction validation.
- [ ] Test upcoming event listing.
- [ ] Test participant invitation listing.
- [ ] Test event attendance listing.
- [ ] Test database transactions.
- [ ] Test repository integration.
- [ ] Test console workflows.
- [ ] Test web workflows.
- [ ] Test cross-interface data consistency.
- [ ] Run the complete Maven test suite.

## 13. Build and Deployment

- [ ] Run `mvn clean verify`.
- [ ] Verify Maven build output.
- [ ] Verify GitHub Actions.
- [ ] Build the WAR file.
- [ ] Deploy the WAR to Tomcat.
- [ ] Verify web application startup.
- [ ] Run the console application through the project classpath.
- [ ] Verify PostgreSQL connectivity from both interfaces.
- [ ] Test the final application workflows.

## 14. Documentation and Delivery

- [ ] Update README.
- [ ] Update project overview.
- [ ] Update requirements if necessary.
- [ ] Update UML if the model changes.
- [ ] Update database documentation if the schema changes.
- [ ] Update implementation plan.
- [ ] Complete project checklist.
- [ ] Complete test plan results.
- [ ] Complete project completion report.
- [ ] Verify GitHub repository structure.
- [ ] Remove temporary files and secrets.
- [ ] Prepare sample data for demonstration.
- [ ] Prepare final project demonstration.

---

**Project Status:** 📌 Planning and Design
