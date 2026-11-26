
# 🧩 UML Domain Model — Event Management System

## 1. Purpose

This document describes the main domain entities, their responsibilities, and their relationships.

The model represents participants, organizations, events, and invitations.

## 2. Main Domain Entities

### 2.1 Participant

`Participant` is the abstract base class for people registered in the system.

Common information:

- Participant ID
- First name
- Last name
- Email
- Phone number

Two participant types inherit from this class:

- `IndividualParticipant`
- `OrganizationRepresentative`

### 2.2 IndividualParticipant

Represents a person registered independently.

It inherits the common participant information and is not associated with an organization.

### 2.3 OrganizationRepresentative

Represents a person registered on behalf of an organization.

It inherits the common participant information and is associated with one organization.

It may also have a role or position title.

### 2.4 Organization

Represents an organization registered with the community center.

An organization can have multiple representatives.

### 2.5 Event

Represents an event organized by the community center.

Event information includes:

- Event ID
- Title
- Description
- Start date and time
- End date and time
- Location
- Capacity
- Organizer name

### 2.6 Invitation

Represents an invitation sent to a participant for a particular event.

It contains:

- Invitation ID
- Invitation status
- Invitation creation date and time
- Response date and time

The invitation status is represented by the `InvitationStatus` enum.

### 2.7 InvitationStatus

Supported values:

- `PENDING`
- `ACCEPTED`
- `DECLINED`

## 3. Domain Class Diagram

```mermaid
classDiagram
    class Participant {
        <<abstract>>
        -long participantId
        -String firstName
        -String lastName
        -String email
        -String phone
        +getDisplayName() String
    }

    class IndividualParticipant {
    }

    class OrganizationRepresentative {
        -String roleTitle
    }

    class Organization {
        -long organizationId
        -String name
        -String registrationNumber
    }

    class Event {
        -long eventId
        -String title
        -String description
        -LocalDateTime startDateTime
        -LocalDateTime endDateTime
        -String location
        -int capacity
        -String organizerName
    }

    class Invitation {
        -long invitationId
        -InvitationStatus status
        -LocalDateTime invitedAt
        -LocalDateTime respondedAt
    }

    class InvitationStatus {
        <<enumeration>>
        PENDING
        ACCEPTED
        DECLINED
    }

    Participant <|-- IndividualParticipant
    Participant <|-- OrganizationRepresentative

    Organization "1" <-- "0..*" OrganizationRepresentative : represents

    Event "1" --> "0..*" Invitation : has
    Participant "1" --> "0..*" Invitation : receives

    Invitation --> InvitationStatus : has status
```

## 4. Relationship Explanation

| Relationship | Cardinality | Explanation |
|---|---|---|
| Participant to IndividualParticipant | Inheritance | An individual participant is a type of participant |
| Participant to OrganizationRepresentative | Inheritance | An organization representative is a type of participant |
| Organization to OrganizationRepresentative | One-to-many | One organization can have multiple representatives |
| Event to Invitation | One-to-many | One event can have multiple invitations |
| Participant to Invitation | One-to-many | One participant can receive multiple invitations |
| Invitation to Event | Many-to-one | Each invitation belongs to one event |
| Invitation to Participant | Many-to-one | Each invitation belongs to one participant |

A unique constraint on the combination of event and participant ensures that a participant cannot receive duplicate invitations for the same event.

## 5. Important Domain Rules

### Participant Rules

- Every participant must have a unique participant ID.
- An individual participant must not be associated with an organization.
- An organization representative must be associated with an existing organization.
- Email addresses must be valid.
- Email addresses must be unique in the participant registry.

### Organization Rules

- An organization must have a name.
- An organization may have multiple representatives.
- An organization cannot be deleted while referenced by existing representatives unless an explicit deletion policy is implemented.

### Event Rules

- Event title, description, location, and organizer information are required.
- Event end date and time must be later than the start date and time.
- Capacity must be greater than zero.
- Capacity cannot be reduced below the accepted participant count.

### Invitation Rules

- Each invitation belongs to one event and one participant.
- The same participant can be invited only once to an event.
- New invitations cannot be created after the event has started.
- Only accepted invitations consume capacity.
- Invitation response changes must be validated against event start time and available capacity.

## 6. Application Layer Diagram

The domain model is used by the shared service and repository layers.

```mermaid
flowchart TD
    CV[Console View] --> CC[Console Controller]
    WV[JSP Web View] --> WC[Servlet Controller]

    CC --> S[Shared Service Layer]
    WC --> S

    S --> R[Repository Interfaces]
    R --> JR[JDBC Repository Implementations]
    JR --> DB[(PostgreSQL Database)]
```

## 7. Design Notes

- The `Participant` class is abstract because the application registers specific participant types.
- Common participant fields and behaviour belong in the base class.
- Participant-specific information belongs in the relevant subclass.
- `InvitationStatus` should be implemented as a Java enum.
- Service classes should enforce business rules.
- Repository classes should handle persistence rather than business decisions.
- The console and web controllers should use the same services.

---

**Document Status:** Domain Modelling
