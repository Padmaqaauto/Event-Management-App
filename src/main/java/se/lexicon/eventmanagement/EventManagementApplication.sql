-- ============================================================================
-- Event Management System
-- File: EventManagementApplication.sql
-- Purpose: SQL practice and reference queries for the application tables.
-- Database: event_management (PostgreSQL)
--
-- Run schema.sql first so that the tables exist.
--
-- IMPORTANT:
--   * SELECT examples can be run directly.
--   * INSERT, UPDATE and DELETE examples are commented out intentionally.
--     Review the example values, remove the leading comment marks, and run
--     only the statements you intend to execute.
--   * Replace example IDs with IDs that exist in your database.
--   * Deleting an event or participant also deletes its invitations because
--     the invitation foreign keys use ON DELETE CASCADE.
-- ============================================================================


-- ============================================================================
-- 0. DATABASE AND TABLE INFORMATION
-- ============================================================================

-- Check the database currently selected in pgAdmin/psql.
SELECT CURRENT_DATABASE();

-- List the application tables in the public schema.
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE'
ORDER BY table_name;

-- Inspect the column names and data types before running the examples below.
-- This is especially useful if your local participants table was created
-- using an earlier version of the schema.
SELECT
    table_name,
    column_name,
    data_type,
    is_nullable
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name IN ('organizer', 'event', 'participants', 'invitations')
ORDER BY table_name, ordinal_position;


-- ============================================================================
-- 1. ORGANIZER TABLE — CRUD QUERIES
-- Table: public.organizer
-- Columns: id, name, email, created_at, updated_at
-- ============================================================================

-- CREATE: Insert a new organizer.
-- Uncomment and change the sample details before running.
-- INSERT INTO public.organizer (name, email)
-- VALUES ('Alex Morgan', 'alex.morgan@example.com')
-- RETURNING *;

-- READ: Retrieve all organizers.
SELECT *
FROM public.organizer
ORDER BY id;

-- READ: Retrieve one organizer by ID.
SELECT *
FROM public.organizer
WHERE id = 1;

-- READ: Search organizers by name.
SELECT *
FROM public.organizer
WHERE name ILIKE '%alex%'
ORDER BY name;

-- UPDATE: Change an organizer's details.
-- UPDATE public.organizer
-- SET name = 'Alexandra Morgan',
--     email = 'alexandra.morgan@example.com',
--     updated_at = CURRENT_TIMESTAMP
-- WHERE id = 1;

-- DELETE: Delete an organizer only when no events refer to that organizer.
-- The foreign key uses ON DELETE RESTRICT.
-- DELETE FROM public.organizer
-- WHERE id = 1;


-- ============================================================================
-- 2. EVENT TABLE — CRUD QUERIES
-- Table: public.event
-- Columns: id, title, description, start_time, end_time, location,
--          capacity, organizer_id, created_at, updated_at
-- ============================================================================

-- CREATE: Insert a new event.
-- organizer_id must refer to an existing row in public.organizer.
-- INSERT INTO public.event (
--     title,
--     description,
--     start_time,
--     end_time,
--     location,
--     capacity,
--     organizer_id
-- )
-- VALUES (
--     'Java Workshop',
--     'An introductory workshop about Java programming.',
--     TIMESTAMP '2027-02-10 10:00:00',
--     TIMESTAMP '2027-02-10 12:00:00',
--     'Malmo Community Centre',
--     25,
--     1
-- )
-- RETURNING *;

-- READ: Retrieve all events.
SELECT *
FROM public.event
ORDER BY start_time;

-- READ: Retrieve one event by ID.
SELECT *
FROM public.event
WHERE id = 1;

-- READ: Find events by title.
SELECT *
FROM public.event
WHERE title ILIKE '%workshop%'
ORDER BY start_time;

-- READ: Find events at a particular location.
SELECT *
FROM public.event
WHERE location ILIKE '%malmo%'
ORDER BY start_time;

-- READ: Find events within a date/time range.
SELECT *
FROM public.event
WHERE start_time >= TIMESTAMP '2027-01-01 00:00:00'
  AND start_time <  TIMESTAMP '2028-01-01 00:00:00'
ORDER BY start_time;

-- READ: Find upcoming events, sorted from soonest to latest.
SELECT *
FROM public.event
WHERE start_time >= CURRENT_TIMESTAMP
ORDER BY start_time ASC;

-- READ: Find events with a capacity greater than or equal to a value.
SELECT id, title, capacity, location
FROM public.event
WHERE capacity >= 20
ORDER BY capacity DESC;

-- UPDATE: Change event details.
-- The CHECK constraints still require end_time > start_time and capacity > 0.
-- UPDATE public.event
-- SET title = 'Updated Java Workshop',
--     description = 'Updated workshop description.',
--     start_time = TIMESTAMP '2027-02-10 11:00:00',
--     end_time = TIMESTAMP '2027-02-10 13:00:00',
--     location = 'Room 2, Malmo Community Centre',
--     capacity = 30,
--     organizer_id = 1,
--     updated_at = CURRENT_TIMESTAMP
-- WHERE id = 1;

-- DELETE: Delete an event by ID.
-- Related invitations are deleted automatically (ON DELETE CASCADE).
-- DELETE FROM public.event
-- WHERE id = 1;


-- ============================================================================
-- 3. PARTICIPANTS TABLE — CRUD QUERIES
-- Table: public.participants
-- Columns: id, participant_type, email, phone_number, first_name, last_name,
--          organization_name, contact_person
--
-- The example discriminator values below are INDIVIDUAL and ORGANIZATION.
-- Use the exact values stored by your current Java repository if they differ.
-- ============================================================================

-- CREATE: Insert an individual participant.
-- INSERT INTO public.participants (
--     participant_type,
--     email,
--     phone_number,
--     first_name,
--     last_name,
--     organization_name,
--     contact_person
-- )
-- VALUES (
--     'INDIVIDUAL',
--     'sam.taylor@example.com',
--     '+460701234567',
--     'Sam',
--     'Taylor',
--     NULL,
--     NULL
-- )
-- RETURNING *;

-- CREATE: Insert an organization participant.
-- INSERT INTO public.participants (
--     participant_type,
--     email,
--     phone_number,
--     first_name,
--     last_name,
--     organization_name,
--     contact_person
-- )
-- VALUES (
--     'ORGANIZATION',
--     'contact@northwind.example',
--     '+460707654321',
--     NULL,
--     NULL,
--     'Northwind Community Group',
--     'Jordan Lee'
-- )
-- RETURNING *;

-- READ: Retrieve all participants.
SELECT *
FROM public.participants
ORDER BY id;

-- READ: Retrieve one participant by ID.
SELECT *
FROM public.participants
WHERE id = 1;

-- READ: Retrieve individual participants.
SELECT *
FROM public.participants
WHERE participant_type = 'INDIVIDUAL'
ORDER BY last_name, first_name;

-- READ: Retrieve organization participants.
SELECT *
FROM public.participants
WHERE participant_type = 'ORGANIZATION'
ORDER BY organization_name;

-- READ: Search participants by email or phone number.
SELECT *
FROM public.participants
WHERE email ILIKE '%example.com%'
   OR phone_number LIKE '%7012%'
ORDER BY id;

-- UPDATE: Update an individual participant.
-- UPDATE public.participants
-- SET email = 'sam.updated@example.com',
--     phone_number = '+460709998877',
--     first_name = 'Samuel',
--     last_name = 'Taylor'
-- WHERE id = 1
--   AND participant_type = 'INDIVIDUAL';

-- UPDATE: Update an organization participant.
-- UPDATE public.participants
-- SET email = 'new.contact@northwind.example',
--     phone_number = '+460701112233',
--     organization_name = 'Northwind Community Association',
--     contact_person = 'Jordan Lee'
-- WHERE id = 2
--   AND participant_type = 'ORGANIZATION';

-- DELETE: Delete a participant by ID.
-- Related invitations are deleted automatically (ON DELETE CASCADE).
-- DELETE FROM public.participants
-- WHERE id = 1;


-- ============================================================================
-- 4. INVITATIONS TABLE — CRUD QUERIES
-- Table: public.invitations
-- Columns: id, event_id, participant_id, status, created_at
-- Allowed statuses: PENDING, ACCEPTED, DECLINED
-- ============================================================================

-- CREATE: Invite a participant to an event.
-- The event and participant IDs must already exist.
-- The UNIQUE constraint prevents inviting the same participant to the same
-- event more than once.
-- INSERT INTO public.invitations (event_id, participant_id, status)
-- VALUES (1, 1, 'PENDING')
-- RETURNING *;

-- READ: Retrieve all invitations.
SELECT *
FROM public.invitations
ORDER BY created_at DESC, id DESC;

-- READ: Retrieve one invitation by ID.
SELECT *
FROM public.invitations
WHERE id = 1;

-- READ: Retrieve invitations for one event.
SELECT *
FROM public.invitations
WHERE event_id = 1
ORDER BY id;

-- READ: Retrieve invitations for one participant.
SELECT *
FROM public.invitations
WHERE participant_id = 1
ORDER BY id;

-- READ: Retrieve invitations with a particular status.
SELECT *
FROM public.invitations
WHERE status = 'PENDING'
ORDER BY created_at;

-- READ: Retrieve accepted invitations.
SELECT *
FROM public.invitations
WHERE status = 'ACCEPTED'
ORDER BY event_id, participant_id;

-- UPDATE: Change an invitation status.
-- The CHECK constraint allows only PENDING, ACCEPTED or DECLINED.
-- UPDATE public.invitations
-- SET status = 'ACCEPTED'
-- WHERE id = 1;

-- DELETE: Delete an invitation by ID.
-- DELETE FROM public.invitations
-- WHERE id = 1;


-- ============================================================================
-- 5. JOIN QUERIES
-- ============================================================================

-- INNER JOIN: Show each event with its organizer details.
-- Only events with a matching organizer are returned.
SELECT
    e.id AS event_id,
    e.title AS event_title,
    e.start_time,
    e.end_time,
    e.location,
    e.capacity,
    o.id AS organizer_id,
    o.name AS organizer_name,
    o.email AS organizer_email
FROM public.event AS e
         INNER JOIN public.organizer AS o
                    ON e.organizer_id = o.id
ORDER BY e.start_time;

-- INNER JOIN: Show invitations with their event and participant details.
SELECT
    i.id AS invitation_id,
    e.id AS event_id,
    e.title AS event_title,
    p.id AS participant_id,
    p.participant_type,
    p.first_name,
    p.last_name,
    p.organization_name,
    p.contact_person,
    p.email,
    i.status,
    i.created_at AS invited_at
FROM public.invitations AS i
         INNER JOIN public.event AS e
                    ON i.event_id = e.id
         INNER JOIN public.participants AS p
                    ON i.participant_id = p.id
ORDER BY e.start_time, p.id;

-- LEFT JOIN: Show every event, including events that have no invitations.
SELECT
    e.id AS event_id,
    e.title,
    e.start_time,
    COUNT(i.id) AS invitation_count
FROM public.event AS e
         LEFT JOIN public.invitations AS i
                   ON e.id = i.event_id
GROUP BY e.id, e.title, e.start_time
ORDER BY e.start_time;

-- LEFT JOIN: Show every participant, including participants who have not
-- received any invitations.
SELECT
    p.id AS participant_id,
    p.participant_type,
    p.first_name,
    p.last_name,
    p.organization_name,
    p.contact_person,
    COUNT(i.id) AS invitation_count
FROM public.participants AS p
         LEFT JOIN public.invitations AS i
                   ON p.id = i.participant_id
GROUP BY
    p.id,
    p.participant_type,
    p.first_name,
    p.last_name,
    p.organization_name,
    p.contact_person
ORDER BY p.id;

-- Show all events and their accepted attendees.
SELECT
    e.id AS event_id,
    e.title AS event_title,
    p.id AS participant_id,
    p.participant_type,
    COALESCE(
            NULLIF(TRIM(CONCAT(p.first_name, ' ', p.last_name)), ''),
            p.organization_name
    ) AS participant_name,
    p.contact_person,
    p.email
FROM public.event AS e
         INNER JOIN public.invitations AS i
                    ON e.id = i.event_id
         INNER JOIN public.participants AS p
                    ON i.participant_id = p.id
WHERE i.status = 'ACCEPTED'
ORDER BY e.start_time, participant_name;


-- ============================================================================
-- 6. BUSINESS-USEFUL FILTERING AND AGGREGATE QUERIES
-- ============================================================================

-- Count invitations for each status.
SELECT
    status,
    COUNT(*) AS total_invitations
FROM public.invitations
GROUP BY status
ORDER BY status;

-- Count accepted participants for each event.
SELECT
    e.id AS event_id,
    e.title,
    e.capacity,
    COUNT(i.id) FILTER (WHERE i.status = 'ACCEPTED') AS accepted_count
FROM public.event AS e
         LEFT JOIN public.invitations AS i
                   ON e.id = i.event_id
GROUP BY e.id, e.title, e.capacity
ORDER BY e.start_time;

-- Calculate available places for each event.
-- Only ACCEPTED invitations consume capacity.
SELECT
    e.id AS event_id,
    e.title,
    e.capacity,
    COUNT(i.id) FILTER (WHERE i.status = 'ACCEPTED') AS accepted_count,
    e.capacity - COUNT(i.id) FILTER (WHERE i.status = 'ACCEPTED')
        AS available_places
FROM public.event AS e
         LEFT JOIN public.invitations AS i
                   ON e.id = i.event_id
GROUP BY e.id, e.title, e.capacity
ORDER BY e.start_time;

-- Find events that are already full.
SELECT
    e.id AS event_id,
    e.title,
    e.capacity,
    COUNT(i.id) FILTER (WHERE i.status = 'ACCEPTED') AS accepted_count
FROM public.event AS e
         LEFT JOIN public.invitations AS i
                   ON e.id = i.event_id
GROUP BY e.id, e.title, e.capacity
HAVING COUNT(i.id) FILTER (WHERE i.status = 'ACCEPTED') >= e.capacity
ORDER BY e.start_time;

-- Find all events to which one participant has been invited.
SELECT
    p.id AS participant_id,
    e.id AS event_id,
    e.title,
    e.start_time,
    e.location,
    i.status
FROM public.participants AS p
         INNER JOIN public.invitations AS i
                    ON p.id = i.participant_id
         INNER JOIN public.event AS e
                    ON i.event_id = e.id
WHERE p.id = 1
ORDER BY e.start_time;

-- Find pending invitations for events that have not started yet.
SELECT
    i.id AS invitation_id,
    e.title AS event_title,
    e.start_time,
    p.email,
    i.status
FROM public.invitations AS i
         INNER JOIN public.event AS e
                    ON i.event_id = e.id
         INNER JOIN public.participants AS p
                    ON i.participant_id = p.id
WHERE i.status = 'PENDING'
  AND e.start_time >= CURRENT_TIMESTAMP
ORDER BY e.start_time;


-- ============================================================================
-- 7. TRANSACTION EXAMPLE
-- Run manually as one transaction only after reviewing the target ID.
-- This example changes a pending invitation to accepted.
-- The Java InvitationService is responsible for capacity validation and
-- concurrency handling in the application. This simple SQL example does not
-- replace that business logic.
-- ============================================================================

-- BEGIN;
-- UPDATE public.invitations
-- SET status = 'ACCEPTED'
-- WHERE id = 1
--   AND status = 'PENDING';
-- SELECT * FROM public.invitations WHERE id = 1;
-- COMMIT;
-- Use ROLLBACK instead of COMMIT to undo the change.