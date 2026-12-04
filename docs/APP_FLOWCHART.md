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
    G -->|1-11| I[Run selected console operation]
    I --> J{Recoverable error?}
    J -->|Yes| K[Display error]
    J -->|No| L[Display result]
    K --> F
    L --> F
```

## 2. Participant Registration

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

## 3. Event Creation

```mermaid
flowchart TD
    A([Start]) --> B[Read event fields]
    B --> C[Select existing organizer ID]
    C --> D[Construct Event]
    D --> E{Title, dates, location, capacity, organizer valid?}
    E -->|No| F[Display validation error]
    E -->|Yes| G[EventService.createEvent]
    G --> H[JdbcEventRepository.save]
    H --> I[(PostgreSQL event table)]
    I --> J[Display event ID and details]
    F --> A
```

## 4. Invitation Creation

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

## 5. Invitation Status Update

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

## 6. Listing and Attendance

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
