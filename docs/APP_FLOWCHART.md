# Application Flowchart - Event Management System

## 1. Overall Console Flow

```mermaid
flowchart TD
    A([Start]) --> B[Start ConsoleApplication]
    B --> C[Create database connection]
    C --> D[Create JDBC repositories]
    D --> E[Create services]
    E --> F[Display numbered menu]
    F --> G{Read menu choice}
    G -->|0| H([Exit])
    G -->|1-12| I[Run selected console operation]
    I --> J{Recoverable error?}
    J -->|Yes| K[Display error]
    J -->|No| L[Display result]
    K --> F
    L --> F
```

## 2. Organizer Registration

Organizer registration is an application setup operation that provides the organizer ID required when creating an event.

```mermaid
flowchart TD
    A([Start]) --> B[Read organizer name and email]
    B --> C[Construct Organizer]
    C --> D{Organizer details valid?}
    D -->|No| E[Display validation error]
    D -->|Yes| F[OrganizerService.registerOrganizer]
    F --> G[OrganizerRepository.save]
    G --> H[JdbcOrganizerRepository]
    H --> I[(PostgreSQL organizer table)]
    I --> J[Return organizer with generated ID]
    J --> K[Display ID and organizer details]
    E --> A
```

## 3. Participant Registration

```mermaid
flowchart TD
    A([Start]) --> B[Choose individual or organization participant]
    B --> C[Read participant fields]
    C --> D[Construct Participant subclass]
    D --> E[ParticipantService.registerParticipant]
    E --> F[ParticipantRepository.save]
    F --> G[JdbcParticipantRepository]
    G --> H[(PostgreSQL participants table)]
    H --> I[Return participant with generated ID]
    I --> J[Display result]
```

## 4. Event Creation

```mermaid
flowchart TD
    A([Start]) --> B[Read event fields]
    B --> C[Ensure an organizer is registered using option 12 if needed]
    C --> D[Select existing organizer ID]
    D --> E[Construct Event]
    E --> F{Title, dates, location, capacity, organizer valid?}
    F -->|No| G[Display validation error]
    F -->|Yes| H[EventService.createEvent]
    H --> I[JdbcEventRepository.save]
    I --> J[(PostgreSQL event table)]
    J --> K[Display event ID and details]
    G --> A
```

## 5. Invitation Creation

```mermaid
flowchart TD
    A([Start]) --> B[Read event ID]
    B --> C[Read participant ID]
    C --> D[Retrieve event and participant]
    D --> E{Records exist?}
    E -->|No| F[Display missing record error]
    E -->|Yes| G[InvitationService.createInvitation]
    G --> H{Duplicate event-participant pair?}
    H -->|Yes| I[Reject duplicate invitation]
    H -->|No| J[Create PENDING invitation]
    J --> K[JdbcInvitationRepository.save]
    K --> L[(PostgreSQL invitations table)]
    L --> M[Display invitation]
    F --> A
    I --> A
```

## 6. Invitation Status Update

```mermaid
flowchart TD
    A([Start]) --> B[Read invitation ID]
    B --> C[Retrieve invitation]
    C --> D[Read PENDING, ACCEPTED, or DECLINED]
    D --> E[InvitationService.updateInvitationStatus]
    E --> F[Begin JDBC transaction]
    F --> G[Lock event row]
    G --> H[Read current invitation status]
    H --> I{New status is ACCEPTED and current is not?}
    I -->|Yes| J[Count accepted invitations]
    J --> K{Accepted count is below capacity?}
    K -->|No| L[Rollback and reject]
    K -->|Yes| M[Update status]
    I -->|No| M
    M --> N[Commit]
    N --> O[Return updated invitation]
    L --> P[Display capacity error]
    O --> Q[Display updated status]
    P --> A
    Q --> A
```

## 7. Listing and Attendance

```mermaid
flowchart TD
    A([Start]) --> B{Select listing operation}
    B -->|Upcoming events| C[Filter future events and sort]
    B -->|Event invitations| D[Retrieve invitations by event ID]
    B -->|Participant events| E[Retrieve invitations by participant ID]
    B -->|Attendance| F[Retrieve event invitations and filter ACCEPTED]
    B -->|All participants| G[Retrieve all participants]
    C --> H[Display console results]
    D --> H
    E --> H
    F --> H
    G --> H
```
