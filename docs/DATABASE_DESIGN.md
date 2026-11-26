
# 🗄️ Database Design — Event Management System

## 1. Purpose

This document describes the planned PostgreSQL database structure for the Event Management System.

The database will store:

- Organizations
- Participants
- Events
- Invitations

The console and web applications will use the same database through the shared repository layer and JDBC.

## 2. Database

| Property | Value |
|---|---|
| Database system | PostgreSQL |
| Database name | `event_management` |
| Database access | JDBC |
| Main schema | `public` |

## 3. Entity Relationship Diagram

```mermaid
erDiagram
    ORGANIZATIONS ||--o{ PARTICIPANTS : has
    PARTICIPANTS ||--o{ INVITATIONS : receives
    EVENTS ||--o{ INVITATIONS : contains

    ORGANIZATIONS {
        BIGINT organization_id PK
        VARCHAR name
        VARCHAR registration_number UK
    }

    PARTICIPANTS {
        BIGINT participant_id PK
        VARCHAR participant_type
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR role_title
        BIGINT organization_id FK
    }

    EVENTS {
        BIGINT event_id PK
        VARCHAR title
        TEXT description
        TIMESTAMPTZ start_date_time
        TIMESTAMPTZ end_date_time
        VARCHAR location
        INTEGER capacity
        VARCHAR organizer_name
    }

    INVITATIONS {
        BIGINT invitation_id PK
        BIGINT event_id FK
        BIGINT participant_id FK
        VARCHAR status
        TIMESTAMPTZ invited_at
        TIMESTAMPTZ responded_at
    }
```

## 4. Table Design

### 4.1 `organizations`

Stores organizations registered with the community center.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `organization_id` | BIGINT | Primary key, generated | Unique organization ID |
| `name` | VARCHAR(150) | NOT NULL | Organization name |
| `registration_number` | VARCHAR(80) | UNIQUE, nullable | Organization registration number |

### 4.2 `participants`

Stores both individual participants and organization representatives.

A single table is used for both participant types. The `participant_type` column identifies the type.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `participant_id` | BIGINT | Primary key, generated | Unique participant ID |
| `participant_type` | VARCHAR(40) | NOT NULL | `INDIVIDUAL` or `ORGANIZATION_REPRESENTATIVE` |
| `first_name` | VARCHAR(100) | NOT NULL | First name |
| `last_name` | VARCHAR(100) | NOT NULL | Last name |
| `email` | VARCHAR(255) | NOT NULL, UNIQUE | Participant email |
| `phone` | VARCHAR(30) | Nullable | Phone number |
| `role_title` | VARCHAR(100) | Nullable | Representative's role |
| `organization_id` | BIGINT | Nullable foreign key | Associated organization |

Rules:

- An `INDIVIDUAL` must have `organization_id` set to NULL.
- An `ORGANIZATION_REPRESENTATIVE` must have an `organization_id`.
- `role_title` is optional.

### 4.3 `events`

Stores events organized by the community center.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `event_id` | BIGINT | Primary key, generated | Unique event ID |
| `title` | VARCHAR(200) | NOT NULL | Event title |
| `description` | TEXT | NOT NULL | Event description |
| `start_date_time` | TIMESTAMPTZ | NOT NULL | Event start |
| `end_date_time` | TIMESTAMPTZ | NOT NULL | Event end |
| `location` | VARCHAR(255) | NOT NULL | Event location |
| `capacity` | INTEGER | NOT NULL, greater than zero | Maximum accepted participants |
| `organizer_name` | VARCHAR(150) | NOT NULL | Responsible staff contact |

`TIMESTAMPTZ` stores a timestamp with time zone information. Application date/time handling must use a consistent timezone strategy.

### 4.4 `invitations`

Stores invitations sent to participants.

| Column | Type | Constraints | Description |
|---|---|---|---|
| `invitation_id` | BIGINT | Primary key, generated | Unique invitation ID |
| `event_id` | BIGINT | NOT NULL, foreign key | Related event |
| `participant_id` | BIGINT | NOT NULL, foreign key | Invited participant |
| `status` | VARCHAR(20) | NOT NULL | Invitation status |
| `invited_at` | TIMESTAMPTZ | NOT NULL | Invitation creation time |
| `responded_at` | TIMESTAMPTZ | Nullable | Last response time |

Supported statuses:

- `PENDING`
- `ACCEPTED`
- `DECLINED`

A unique constraint on `(event_id, participant_id)` prevents duplicate invitations.

## 5. Table Relationships

### Organization and Participant

- An organization can have zero or many representatives.
- Each organization representative belongs to one organization.
- An individual participant is not linked to an organization.

### Event and Invitation

- An event can have zero or many invitations.
- Each invitation belongs to one event.

### Participant and Invitation

- A participant can receive zero or many invitations.
- Each invitation belongs to one participant.

### Event and Participant

There is a many-to-many relationship between events and participants, represented by the `invitations` table.

The invitation table stores the relationship and the participant's response.

## 6. Important Database Rules

### Duplicate Invitation Prevention

The constraint:

```sql
UNIQUE (event_id, participant_id)
```

ensures that the same participant cannot be invited to the same event more than once.

### Capacity Validation

Only invitations with the status `ACCEPTED` count towards event capacity.

The available places are:

```text
Available Places = Event Capacity - Accepted Invitation Count
```

Capacity validation must happen in the service layer and inside a database transaction.

### Transaction Strategy for Acceptance

When an invitation is accepted:

1. Start a transaction.
2. Lock the corresponding event row using `SELECT ... FOR UPDATE`.
3. Retrieve the invitation and check its current status.
4. Verify that the event has not started.
5. Count the accepted invitations for the event.
6. If the invitation is not already accepted, compare the count with capacity.
7. Update the invitation status if a place is available.
8. Commit the transaction.
9. Roll back the transaction when a validation or database error occurs.

Locking the event row serializes competing acceptance requests for the same event, provided all acceptance operations follow this transaction strategy.

### Capacity Updates

Before reducing event capacity:

1. Retrieve the current accepted invitation count.
2. Compare the count with the proposed capacity.
3. Reject the update if the proposed capacity is lower than accepted attendance.
4. Save the updated capacity only when the rule is satisfied.



## 7. Data Integrity Considerations

- Use primary keys for all tables.
- Use foreign keys to maintain relationships.
- Use unique constraints to prevent duplicate records.
- Use check constraints for supported values and valid ranges.
- Use transactions for operations involving multiple dependent queries.
- Use parameterized SQL statements in Java.
- Avoid deleting historical records without an explicit business rule.
- Keep database credentials outside the Git repository.

## 8. Timezone Considerations

The database uses `TIMESTAMPTZ` for event and invitation timestamps.

The application must use a consistent timezone strategy when reading and writing timestamps. Java should use suitable date/time types, such as `OffsetDateTime` or `Instant`, for values representing actual points in time.

The application should format timestamps for users in the intended display timezone.

---

**Document Status:** Database Design Planning
