
package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.exception.InvitationNotFoundException;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.Invitation;
import se.lexicon.eventmanagement.model.InvitationStatus;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.InvitationRepository;

import java.util.List;
import java.util.Optional;

/**
 * Handles invitation creation, retrieval, status updates and deletion.
 */
public class InvitationService {

    private final InvitationRepository invitationRepository;

    public InvitationService(InvitationRepository invitationRepository) {

        if (invitationRepository == null) {
            throw new IllegalArgumentException(
                    "invitationRepository cannot be null."
            );
        }

        this.invitationRepository = invitationRepository;
    }

    // --------------------------------------------------
    // INVITATION CREATION
    // --------------------------------------------------

    public Invitation createInvitation(Event event, Participant participant) {

        if (event == null || event.getId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid, persisted event is required."
            );
        }

        if (participant == null || participant.getId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid, registered participant is required."
            );
        }

        List<Invitation> existingInvitations =
                invitationRepository.findByEventId(event.getId());

        boolean alreadyInvited = existingInvitations.stream()
                .anyMatch(invitation ->
                        invitation.getParticipant().getId()
                                == participant.getId()
                );

        if (alreadyInvited) {
            throw new DuplicateInvitationException(
                    "This participant has already been invited to this event."
            );
        }

        Invitation invitation = new Invitation(event, participant);

        return invitationRepository.save(invitation);
    }

    // --------------------------------------------------
    // RETRIEVAL
    // --------------------------------------------------

    public Optional<Invitation> getInvitationById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invitation ID must be greater than zero."
            );
        }

        return invitationRepository.findById(id);
    }

    public List<Invitation> getAllInvitations() {

        return invitationRepository.findAll();
    }

    public List<Invitation> getInvitationsByEventId(long eventId) {

        if (eventId <= 0) {
            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }

        return invitationRepository.findByEventId(eventId);
    }

    public List<Invitation> filterInvitationsByStatus(
            List<Invitation> invitations,
            InvitationStatus status) {

        if (invitations == null) {
            throw new IllegalArgumentException(
                    "Invitations cannot be null."
            );
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Invitation status cannot be null."
            );
        }

        return invitations.stream()
                .filter(invitation -> invitation.getStatus() == status)
                .toList();
    }

    public List<Invitation> getInvitationsByParticipantId(long participantId) {

        if (participantId <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        return invitationRepository.findByParticipantId(participantId);
    }

    // --------------------------------------------------
    // STATUS UPDATE
    // --------------------------------------------------

    public Invitation updateInvitationStatus(
            long invitationId,
            InvitationStatus newStatus) {

        if (invitationId <= 0) {
            throw new IllegalArgumentException(
                    "Invitation ID must be greater than zero."
            );
        }

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Invitation status cannot be null."
            );
        }

        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new InvitationNotFoundException(
                        "Invitation not found with ID: " + invitationId
                ));

        validateStatusTransition(invitation.getStatus(), newStatus);

        // Enforce event capacity only when changing to ACCEPTED.
        if (newStatus == InvitationStatus.ACCEPTED
                && invitation.getStatus() != InvitationStatus.ACCEPTED) {

            long acceptedCount = invitationRepository
                    .findByEventId(invitation.getEvent().getId())
                    .stream()
                    .filter(existingInvitation ->
                            existingInvitation.getStatus()
                                    == InvitationStatus.ACCEPTED
                    )
                    .count();

            if (acceptedCount >= invitation.getEvent().getCapacity()) {
                throw new EventCapacityExceededException(
                        "Event capacity has been reached. "
                                + "This invitation cannot be accepted."
                );
            }
        }

        Invitation updatedInvitation = new Invitation(
                invitation.getId(),
                invitation.getEvent(),
                invitation.getParticipant(),
                newStatus,
                invitation.getCreatedAt()
        );

        return invitationRepository.update(updatedInvitation);
    }


    private void validateStatusTransition(
            InvitationStatus currentStatus,
            InvitationStatus newStatus) {

        boolean isValidTransition = switch (currentStatus) {
            case PENDING, ACCEPTED, DECLINED ->
                    newStatus == InvitationStatus.PENDING
                            || newStatus == InvitationStatus.ACCEPTED
                            || newStatus == InvitationStatus.DECLINED;

        };

        if (!isValidTransition) {
            throw new IllegalArgumentException(
                    "Invalid invitation status transition."
            );
        }
    }
    // --------------------------------------------------
    // DELETE
    // --------------------------------------------------

    public boolean deleteInvitation(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invitation ID must be greater than zero."
            );
        }

        return invitationRepository.deleteById(id);
    }

    public int getAvailableSpots(Event event) {

        if (event == null || event.getId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid, persisted event is required."
            );
        }

        long acceptedCount = invitationRepository
                .findByEventId(event.getId())
                .stream()
                .filter(invitation ->
                        invitation.getStatus() == InvitationStatus.ACCEPTED
                )
                .count();

        long availableSpots = event.getCapacity() - acceptedCount;

        return (int) Math.max(0, availableSpots);
    }

}
