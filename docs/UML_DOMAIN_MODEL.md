# UML Domain Model - Event Management System

## 1. Domain Classes

The implementation uses an abstract `Participant` with two concrete subclasses.

### Participant

Common fields:

- `id`
- `email`
- `phoneNumber`

The abstract method `getParticipantName()` provides a display name for each participant type.

### IndividualParticipant

- `firstName`
- `lastName`

Its display name is the first and last name. It is not associated with an organization.

### OrganizationParticipant

- `organizationName`
- `contactPerson`

It represents a person or contact acting for a company or organization. The current implementation stores organization name and contact person in the participant record; it does not contain a separate organization entity or organization CRUD module.

### Organizer

- `id`
- `name`
- `email`
- `createdAt`
- `updatedAt`

An organizer is the responsible staff/contact associated with an event.

### Event

- `id`
- `title`
- `description`
- `startDateTime`
- `endDateTime`
- `location`
- `capacity`
- `organizer`
- `createdAt`
- `updatedAt`

### Invitation

- `id`
- `event`
- `participant`
- `status`
- `createdAt`

### InvitationStatus

Supported enum values:

- `PENDING`
- `ACCEPTED`
- `DECLINED`

## 2. Class Diagram

```mermaid
classDiagram
    class Participant {
        <<abstract>>
        -long id
        -String email
        -String phoneNumber
        +getParticipantName() String
    }

    class IndividualParticipant {
        -String firstName
        -String lastName
    }

    class OrganizationParticipant {
        -String organizationName
        -String contactPerson
    }

    class Organizer {
        -long id
        -String name
        -String email
    }

    class Event {
        -long id
        -String title
        -String description
        -LocalDateTime startDateTime
        -LocalDateTime endDateTime
        -String location
        -int capacity
    }

    class Invitation {
        -long id
        -InvitationStatus status
        -LocalDateTime createdAt
    }

    class InvitationStatus {
        <<enumeration>>
        PENDING
        ACCEPTED
        DECLINED
    }

    Participant <|-- IndividualParticipant
    Participant <|-- OrganizationParticipant
    Organizer "1" --> "0..*" Event : responsible for
    Event "1" --> "0..*" Invitation : has
    Participant "1" --> "0..*" Invitation : receives
    Invitation --> InvitationStatus : has
```

## 3. Relationships

| Relationship | Explanation |
|---|---|
| `IndividualParticipant` inherits `Participant` | It represents a person registered independently |
| `OrganizationParticipant` inherits `Participant` | It represents an organization representative/contact |
| `Organizer` to `Event` | An event identifies the responsible organizer |
| `Event` to `Invitation` | An event can have multiple invitations |
| `Participant` to `Invitation` | A participant can receive invitations to multiple events |
| `Invitation` to `InvitationStatus` | The response is represented by a Java enum |

The `(event_id, participant_id)` invitation pair must be unique in the database.

## 4. Layer Responsibilities

```mermaid
flowchart LR
    C[Console Menu and Runner] --> S[Services]
    S --> R[Repository Interfaces]
    R --> J[JDBC Repositories]
    J --> D[(PostgreSQL)]
```

- Constructors enforce domain invariants.
- Services enforce application operations and invitation capacity checks.
- Repositories perform SQL operations and object mapping.
- The console layer collects input and displays results.

## 5. DAO / Repository Layer Class Diagram

The application depends on repository interfaces; the JDBC classes provide their PostgreSQL implementations. `JdbcInvitationRepository` also uses the event and participant repositories to map invitation rows to domain objects.

```mermaid
classDiagram
    class EventRepository {
        <<interface>>
        +save(Event) Event
        +findById(long) Optional~Event~
        +findAll() List~Event~
        +update(Event) Event
        +deleteById(long) boolean
    }
    class InvitationRepository {
        <<interface>>
        +save(Invitation) Invitation
        +findById(long) Optional~Invitation~
        +findAll() List~Invitation~
        +findByEventId(long) List~Invitation~
        +findByParticipantId(long) List~Invitation~
        +update(Invitation) Invitation
        +deleteById(long) boolean
    }
    class OrganizerRepository {
        <<interface>>
        +save(Organizer) Organizer
        +findById(long) Optional~Organizer~
        +findAll() List~Organizer~
    }
    class ParticipantRepository {
        <<interface>>
        +save(Participant) Participant
        +findById(long) Optional~Participant~
        +findAll() List~Participant~
        +update(Participant) Participant
        +deleteById(long) boolean
    }
    class JdbcEventRepository
    class JdbcInvitationRepository
    class JdbcOrganizerRepository
    class JdbcParticipantRepository
    class DatabaseConnection {
        +getConnection() Connection
    }

    EventRepository <|.. JdbcEventRepository
    InvitationRepository <|.. JdbcInvitationRepository
    OrganizerRepository <|.. JdbcOrganizerRepository
    ParticipantRepository <|.. JdbcParticipantRepository
    JdbcEventRepository --> DatabaseConnection : obtains connections
    JdbcInvitationRepository --> DatabaseConnection : obtains connections
    JdbcOrganizerRepository --> DatabaseConnection : obtains connections
    JdbcParticipantRepository --> DatabaseConnection : obtains connections
    JdbcInvitationRepository --> EventRepository : resolves event rows
    JdbcInvitationRepository --> ParticipantRepository : resolves participant rows
```

## 6. Service Layer Class Diagram

Each service delegates persistence to its repository interface. The invitation service relies on invitation records to apply duplicate-invitation and capacity rules.

```mermaid
classDiagram
    class EventService {
        +createEvent(Event) Event
        +updateEvent(Event) Event
        +deleteEvent(long) boolean
        +getEventById(long) Optional~Event~
        +getUpcomingEvents() List~Event~
        +getEventsSortedByStartDate() List~Event~
        +getEventsByLocation(String) List~Event~
    }
    class InvitationService {
        +createInvitation(Event, Participant) Invitation
        +getInvitationById(long) Optional~Invitation~
        +getAllInvitations() List~Invitation~
        +getInvitationsByEventId(long) List~Invitation~
        +getInvitationsByParticipantId(long) List~Invitation~
        +filterInvitationsByStatus(List~Invitation~, InvitationStatus) List~Invitation~
        +updateInvitationStatus(long, InvitationStatus) Invitation
        +deleteInvitation(long) boolean
        +getAvailableSpots(Event) int
    }
    class OrganizerService {
        +registerOrganizer(Organizer) Organizer
        +getOrganizerById(long) Optional~Organizer~
        +getAllOrganizers() List~Organizer~
    }
    class ParticipantService {
        +registerParticipant(Participant) Participant
        +getParticipantById(long) Optional~Participant~
        +getAllParticipants() List~Participant~
        +updateParticipant(Participant) Participant
        +deleteParticipant(long) boolean
    }
    class EventRepository {
        <<interface>>
    }
    class InvitationRepository {
        <<interface>>
    }
    class OrganizerRepository {
        <<interface>>
    }
    class ParticipantRepository {
        <<interface>>
    }

    EventService --> EventRepository : persists and retrieves events
    InvitationService --> InvitationRepository : manages invitations
    OrganizerService --> OrganizerRepository : manages organizers
    ParticipantService --> ParticipantRepository : manages participants
```

Console option 8 invokes `filterInvitationsByStatus(List<Invitation>, InvitationStatus)` for status-specific results; ALL displays the unfiltered event invitations. Option 7 obtains the value displayed for available spots by calling `InvitationService.getAvailableSpots(Event)` for each upcoming event.

## 7. Application Layer Class Diagram

`ConsoleApplication` is the composition root: it configures database access, constructs JDBC repositories and services, then injects the services into the console runner.

```mermaid
classDiagram
    class EventManagementApplication {
        +main(String[]) void
    }
    class ConsoleApplication {
        -ConsoleMenuRunner consoleMenuRunner
        +start() void
    }
    class ConsoleMenuRunner {
        -ConsoleMenu menu
        -EventService eventService
        -ParticipantService participantService
        -InvitationService invitationService
        -OrganizerService organizerService
        +run() void
    }
    class ConsoleMenu {
        +display() void
        +readChoice() String
        +readInput(String) String
    }
    class DatabaseConfig
    class DatabaseConnection
    class JdbcEventRepository
    class JdbcInvitationRepository
    class JdbcOrganizerRepository
    class JdbcParticipantRepository
    class EventService
    class InvitationService
    class OrganizerService
    class ParticipantService

    EventManagementApplication --> ConsoleApplication : creates
    ConsoleApplication --> DatabaseConfig : creates
    ConsoleApplication --> DatabaseConnection : creates
    DatabaseConnection --> DatabaseConfig : reads settings from
    ConsoleApplication --> JdbcEventRepository : creates
    ConsoleApplication --> JdbcInvitationRepository : creates
    ConsoleApplication --> JdbcOrganizerRepository : creates
    ConsoleApplication --> JdbcParticipantRepository : creates
    ConsoleApplication --> EventService : creates with EventRepository
    ConsoleApplication --> InvitationService : creates with InvitationRepository
    ConsoleApplication --> OrganizerService : creates with OrganizerRepository
    ConsoleApplication --> ParticipantService : creates with ParticipantRepository
    ConsoleApplication --> ConsoleMenuRunner : creates with services
    ConsoleMenuRunner --> ConsoleMenu : reads and displays input
    ConsoleMenuRunner --> EventService : invokes
    ConsoleMenuRunner --> InvitationService : invokes
    ConsoleMenuRunner --> OrganizerService : invokes
    ConsoleMenuRunner --> ParticipantService : invokes
```

The application remains a standalone console program. The web controller classes present in the source tree are not part of this console startup flow.

## 8. Domain Rules

- Individual names and organization participant fields must be present.
- Email and required phone values must be present.
- Event end time must be later than start time.
- Event capacity must be greater than zero.
- One participant cannot receive duplicate invitations for one event.
- Only `ACCEPTED` invitations consume capacity.
- Status values must be one of the three enum constants.
