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

## 5. Domain Rules

- Individual names and organization participant fields must be present.
- Email and required phone values must be present.
- Event end time must be later than start time.
- Event capacity must be greater than zero.
- One participant cannot receive duplicate invitations for one event.
- Only `ACCEPTED` invitations consume capacity.
- Status values must be one of the three enum constants.
