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
    G -->|1-6, 9-12| I[Run selected console operation]
    G -->|7| J[Get upcoming events]
    J --> K[Calculate and display available spots]
    G -->|8| L[Retrieve invitations for selected event]
    L --> M{Select invitation filter}
    M -->|ALL| N[Display all event invitations]
    M -->|PENDING| O[Filter pending invitations]
    M -->|ACCEPTED| P[Filter accepted invitations]
    M -->|DECLINED| Q[Filter declined invitations]
    I --> R{Recoverable error?}
    R -->|Yes| S[Display error]
    R -->|No| T[Display result]
    K --> F
    N --> F
    O --> F
    P --> F
    Q --> F
    S --> F
    T --> F
```

## 2. Organizer Registration

Organizer registration is an application setup operation that provides the organizer ID required when creating an event.

```mermaid
flowchart TD
    A([Main menu]) --> B[Select option 12: Register Organizer]
    B --> C[Read organizer name and email]
    C --> D[Construct Organizer]
    D --> E{Organizer details valid?}
    E -->|No| F[Display validation error]
    E -->|Yes| G[OrganizerService.registerOrganizer]
    G --> H[OrganizerRepository.save]
    H --> I[JdbcOrganizerRepository]
    I --> J[(PostgreSQL organizer table)]
    J --> K[Return organizer with generated ID]
    K --> L[Display ID and organizer details]
    F --> M([Return to main menu])
    L --> M
```

## 3. Participant Registration

```mermaid
flowchart TD
    A([Main menu]) --> B[Select option 1: Register Participant]
    B --> C[Choose individual or organization participant]
    C --> D[Read participant fields]
    D --> E[Construct Participant subclass]
    E --> F[ParticipantService.registerParticipant]
    F --> G[ParticipantRepository.save]
    G --> H[JdbcParticipantRepository]
    H --> I[(PostgreSQL participants table)]
    I --> J[Return participant with generated ID]
    J --> K[Display result and return to main menu]
```

## 4. Event Creation

```mermaid
flowchart TD
    A([Main menu]) --> B[Select option 2: Create Event]
    B --> C[Read event fields]
    C --> D[Ensure an organizer is registered using option 12 if needed]
    D --> E[Select existing organizer ID]
    E --> F[Construct Event]
    F --> G{Title, dates, location, capacity, organizer valid?}
    G -->|No| H[Display validation error]
    G -->|Yes| I[EventService.createEvent]
    I --> J[JdbcEventRepository.save]
    J --> K[(PostgreSQL event table)]
    K --> L[Display event ID and details]
    H --> M([Return to main menu])
    L --> M
```

## 5. Invitation Creation

```mermaid
flowchart TD
    A([Main menu]) --> B[Select option 5: Invite Participant]
    B --> C[Read event ID]
    C --> D[Read participant ID]
    D --> E[Retrieve event and participant]
    E --> F{Records exist?}
    F -->|No| G[Display missing record error]
    F -->|Yes| H[InvitationService.createInvitation]
    H --> I{Duplicate event-participant pair?}
    I -->|Yes| J[Display duplicate invitation error]
    I -->|No| K[Create PENDING invitation]
    K --> L[JdbcInvitationRepository.save]
    L --> M[(PostgreSQL invitations table)]
    M --> N[Display invitation]
    G --> O([Return to main menu])
    J --> O
    N --> O
```

## 6. Invitation Status Update

```mermaid
flowchart TD
    A([Main menu]) --> B[Select option 6: Update Invitation Status]
    B --> C[Read invitation ID]
    C --> D[Retrieve invitation]
    D --> E[Read PENDING, ACCEPTED, or DECLINED]
    E --> F[InvitationService.updateInvitationStatus]
    F --> G[Begin JDBC transaction]
    G --> H[Lock event row]
    H --> I[Read current invitation status]
    I --> J{New status is ACCEPTED and current is not?}
    J -->|Yes| K[Count accepted invitations]
    K --> L{Accepted count is below capacity?}
    L -->|No| M[Rollback and reject]
    L -->|Yes| N[Update status]
    J -->|No| N
    N --> O[Commit]
    O --> P[Return updated invitation]
    M --> Q[Display capacity error]
    P --> R[Display updated status]
    Q --> S([Return to main menu])
    R --> S
```

## 7. Listing and Attendance

```mermaid
flowchart TD
    A([Main menu]) --> B{Select listing option}
    B -->|7: Upcoming events| C[Filter future events and sort chronologically]
    C --> D[Calculate and display available spots]
    B -->|8: Event invitations| E[Retrieve invitations by event ID]
    E --> F{Choose status filter}
    F -->|ALL| G[Display all invitations]
    F -->|PENDING| H[Filter PENDING invitations]
    F -->|ACCEPTED| I[Filter ACCEPTED invitations]
    F -->|DECLINED| J[Filter DECLINED invitations]
    B -->|9: Participant events| K[Retrieve invitations by participant ID]
    B -->|10: Attendance| L[Retrieve event invitations and filter ACCEPTED]
    B -->|11: All participants| M[Retrieve all participants]
    D --> N[Display console results and return to main menu]
    G --> N
    H --> N
    I --> N
    J --> N
    K --> N
    L --> N
    M --> N
```
