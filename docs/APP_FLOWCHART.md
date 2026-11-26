
# 🔄 Application Flowchart — Event Management System

## 1. Purpose

This document describes the main application workflows.

The application supports two entry points:

- Console Application
- Web Application

Both interfaces use the same service layer, repository layer, and PostgreSQL database.

## 2. Overall Application Flow

```mermaid
flowchart TD
    A([Start]) --> B{Choose Interface}
    B --> C[Console Application]
    B --> D[Web Application]

    C --> E[Console Menu]
    D --> F[Open Web Application]

    E --> G[Console Controller]
    F --> H[Servlet Controller]

    G --> I[Shared Service Layer]
    H --> I

    I --> J[Repository Layer]
    J --> K[JDBC]
    K --> L[(PostgreSQL Database)]

    L --> M[Return Data]
    M --> N[Service Layer]
    N --> O{Which Interface?}

    O --> P[Display Console Result]
    O --> Q[Render Web Response]

    P --> R{Continue?}
    Q --> S([End Request])

    R -->|Yes| E
    R -->|No| T([Exit Console])
```

## 3. Participant Registration Flow

```mermaid
flowchart TD
    A([Start]) --> B[Select Participant Management]
    B --> C{Participant Type}

    C -->|Individual| D[Enter Individual Details]
    C -->|Organization Representative| E[Select Organization]
    E --> F[Enter Representative Details]

    D --> G[Validate Input]
    F --> G

    G --> H{Input Valid?}
    H -->|No| I[Display Validation Error]
    I --> B

    H -->|Yes| J[Call Participant Service]
    J --> K[Save Through Repository]
    K --> L[(PostgreSQL)]
    L --> M[Display Result]
    M --> N([End])
```

## 4. Event Creation Flow

```mermaid
flowchart TD
    A([Start]) --> B[Select Create Event]
    B --> C[Enter Event Details]
    C --> D[Validate Required Fields]
    D --> E{Input Valid?}

    E -->|No| F[Display Validation Errors]
    F --> C

    E -->|Yes| G[Validate Date and Time]
    G --> H{End After Start?}

    H -->|No| F
    H -->|Yes| I[Validate Capacity]

    I --> J{Capacity Greater Than Zero?}
    J -->|No| F

    J -->|Yes| K[Call Event Service]
    K --> L[Save Event Through Repository]
    L --> M[(PostgreSQL)]
    M --> N[Display Confirmation]
    N --> O([End])
```

## 5. Invitation Creation Flow

```mermaid
flowchart TD
    A([Start]) --> B[Select Event]
    B --> C[Select Participant]
    C --> D[Call Invitation Service]

    D --> E{Event Started?}
    E -->|Yes| F[Reject Invitation]
    E -->|No| G{Invitation Already Exists?}

    G -->|Yes| H[Display Duplicate Invitation Error]
    G -->|No| I[Create Invitation with PENDING Status]

    I --> J[Save Through Repository]
    J --> K[(PostgreSQL)]
    K --> L[Display Confirmation]

    F --> M([End])
    H --> M
    L --> M
```

## 6. Invitation Acceptance Flow

Invitation acceptance must be handled as a transaction to prevent multiple concurrent requests from exceeding event capacity.

```mermaid
flowchart TD
    A([Start]) --> B[Receive Acceptance Request]
    B --> C[Begin Database Transaction]
    C --> D[Lock Relevant Event Record]
    D --> E[Load Event and Invitation]
    E --> F{Invitation Exists?}

    F -->|No| G[Rollback Transaction]
    F -->|Yes| H{Event Already Started?}

    H -->|Yes| G
    H -->|No| I{Already Accepted?}

    I -->|Yes| J[Keep Existing Accepted Status]
    I -->|No| K[Count Accepted Invitations]

    K --> L{Capacity Available?}
    L -->|No| G
    L -->|Yes| M[Update Status to ACCEPTED]

    M --> N[Commit Transaction]
    J --> N

    N --> O[Return Result]
    G --> P[Return Capacity or Validation Error]
    O --> Q([End])
    P --> Q
```

### Important Transaction Notes

- The event record should be locked while checking capacity and accepting an invitation.
- The count must include only invitations with status `ACCEPTED`.
- The invitation update and capacity check must happen within the same transaction.
- If the event has no available places, the transaction must be rolled back.
- The database should enforce the unique event-participant invitation combination.

## 7. Upcoming Events Flow

```mermaid
flowchart TD
    A([Start]) --> B[Request Upcoming Events]
    B --> C[Call Event Service]
    C --> D[Retrieve Events from Repository]
    D --> E[Filter Events with Future Start Date/Time]
    E --> F[Sort by Start Date/Time]
    F --> G[Return Event List]
    G --> H[Display Results]
    H --> I([End])
```

## 8. Attendance List Flow

```mermaid
flowchart TD
    A([Start]) --> B[Select Event]
    B --> C[Request Attendance List]
    C --> D[Call Invitation Service]
    D --> E[Retrieve Accepted Invitations]
    E --> F[Load Participant Details]
    F --> G[Return Attendance List]
    G --> H[Display Participants and Count]
    H --> I([End])
```

## 9. Shared Architecture Principle

The two interfaces must not implement business rules independently.

```text
Console View                     Web View
     |                               |
Console Controller             Servlet Controller
     |                               |
     +---------------+---------------+
                     |
                Service Layer
                     |
              Repository Layer
                     |
                PostgreSQL
```

Examples:

- Both interfaces use the same participant registration service.
- Both interfaces use the same event creation service.
- Both interfaces use the same invitation acceptance validation.
- Both interfaces retrieve attendance information through the same service and repository layers.

Only the presentation and request-handling code should differ.

---

**Document Status:** Architecture and Workflow Planning
