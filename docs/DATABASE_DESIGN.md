# Database Design - Event Management System

## 1. Database

- System: PostgreSQL
- Database name: `event_management`
- Schema: `public`
- Access: JDBC with `PreparedStatement`

The Java JDBC repositories use the following logical table names:

| Java/SQL concept | Table |
|---|---|
| Organizer | `public.organizer` |
| Event | `public.event` |
| Participant | `public.participants` |
| Invitation | `public.invitations` |

The repository SQL and domain model are the implementation reference. The schema was reviewed statically for this report; it was not applied to a live PostgreSQL database during the final review.

## 2. Entity Relationships

```mermaid
erDiagram
    ORGANIZER ||--o{ EVENT : responsible_for
    EVENT ||--o{ INVITATIONS : has
    PARTICIPANTS ||--o{ INVITATIONS : receives

    ORGANIZER {
        BIGINT id PK
        VARCHAR name
        VARCHAR email
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    EVENT {
        BIGINT id PK
        VARCHAR title
        TEXT description
        TIMESTAMP start_time
        TIMESTAMP end_time
        VARCHAR location
        INTEGER capacity
        BIGINT organizer_id FK
    }

    PARTICIPANTS {
        BIGINT id PK
        VARCHAR participant_type
        VARCHAR email
        VARCHAR phone_number
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR organization_name
        VARCHAR contact_person
    }

    INVITATIONS {
        BIGINT id PK
        BIGINT event_id FK
        BIGINT participant_id FK
        VARCHAR status
        TIMESTAMP created_at
    }
```

## 3. Organizer Table

`public.organizer` stores the responsible staff/contact for an event.

Expected fields:

- `id`: generated primary key.
- `name`: required.
- `email`: required; the current schema does not enforce uniqueness.
- `created_at`, `updated_at`: timestamps.

`public.event.organizer_id` references `public.organizer.id`.

## 4. Event Table

`public.event` stores event details.

| Column | Implementation/constraint |
|---|---|
| `id` | Generated primary key |
| `title` | Required |
| `description` | Text |
| `start_time` | Required timestamp |
| `end_time` | Required timestamp |
| `location` | Required |
| `capacity` | Positive integer |
| `organizer_id` | Required foreign key |

The event end time must be later than start time.

## 5. Unified Participant Table

`public.participants` stores both participant subclasses.

| Column | Purpose |
|---|---|
| `id` | Generated primary key |
| `participant_type` | `INDIVIDUAL` or `ORGANIZATION` |
| `email` | Required; not unique in the current schema |
| `phone_number` | Required by the current model/repository |
| `first_name` | Required for individuals |
| `last_name` | Required for individuals |
| `organization_name` | Required for organization participants |
| `contact_person` | Required for organization participants |

An individual row sets organization-specific fields to `NULL`. An organization participant row sets first name and last name to `NULL`.

This table is intentionally unified; there is no separate `organizations` table in the actual implementation.

## 6. Invitations Table

`public.invitations` connects events and participants.

- `id`: generated primary key.
- `event_id`: foreign key to `public.event.id`, cascade delete.
- `participant_id`: foreign key to `public.participants.id`, cascade delete.
- `status`: `PENDING`, `ACCEPTED`, or `DECLINED`.
- `created_at`: creation timestamp.

Required integrity rules:

- `UNIQUE (event_id, participant_id)` prevents duplicate invitations.
- `chk_invitation_status` checks the three supported status values.
- Only `ACCEPTED` invitations consume event capacity.
- The available place count is `capacity - COUNT(ACCEPTED invitations)`.

## 7. Transaction Behavior

Invitation acceptance is handled in a JDBC transaction:

1. Disable automatic commit.
2. Find the invitation's event.
3. Lock the event row with `SELECT ... FOR UPDATE`.
4. Read and lock the invitation status.
5. If changing to `ACCEPTED`, count accepted invitations.
6. Reject the update if the count is at capacity.
7. Commit a successful status update.
8. Roll back on validation or SQL failure.

Event and invitation repository operations use `PreparedStatement` and close JDBC resources with try-with-resources.

## 8. SQL File Status

There are two SQL-related project resources:

- `src/main/resources/schema.sql`: Contains only CREATE TABLE statements for the four application tables: organizer, event, participants, and invitations. Primary keys, foreign keys, unique constraints, and check constraints are included in the table definitions.
- `src/main/java/se/lexicon/eventmanagement/EventManagementApplication.sql`: 
    Contains SQL examples organised by table:
    - CRUD queries for all four tables.
    - SELECT, WHERE, ORDER BY, LIKE, and date filtering.
    - INNER JOIN and LEFT JOIN examples.
    - Invitation status and attendance queries.
    - Accepted participant counts and available-place calculations.
    - A transaction example.

Documentation should describe the repository's actual table names and columns: `organizer`, `event`, `participants`, and `invitations`.
