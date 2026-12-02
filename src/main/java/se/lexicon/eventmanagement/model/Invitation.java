
package se.lexicon.eventmanagement.model;

import java.time.LocalDateTime;

/**
 * Represents an invitation sent to a participant for an event.
 */
public class Invitation {

    private final long id;
    private final Event event;
    private final Participant participant;
    private InvitationStatus status;
    private final LocalDateTime createdAt;

    // Constructor for creating a new invitation.
    public Invitation(Event event, Participant participant) {

        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }

        if (participant == null) {
            throw new IllegalArgumentException("Participant cannot be null.");
        }

        this.id = 0;
        this.event = event;
        this.participant = participant;
        this.status = InvitationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor for an invitation already stored in the database.
    public Invitation(
            long id,
            Event event,
            Participant participant,
            InvitationStatus status,
            LocalDateTime createdAt
    ) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invitation ID must be greater than zero.");
        }

        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }

        if (participant == null) {
            throw new IllegalArgumentException("Participant cannot be null.");
        }

        if (status == null) {
            throw new IllegalArgumentException("Invitation status cannot be null.");
        }

        if (createdAt == null) {
            throw new IllegalArgumentException("Creation date cannot be null.");
        }

        this.id = id;
        this.event = event;
        this.participant = participant;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public Participant getParticipant() {
        return participant;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(InvitationStatus status) {

        if (status == null) {
            throw new IllegalArgumentException("Invitation status cannot be null.");
        }

        this.status = status;
    }
}
