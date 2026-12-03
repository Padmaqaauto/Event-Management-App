
package se.lexicon.eventmanagement.repository;

import se.lexicon.eventmanagement.model.Invitation;

import java.util.List;
import java.util.Optional;

public interface InvitationRepository {

    // Save a new invitation
    Invitation save(Invitation invitation);

    // Find an invitation using its ID
    Optional<Invitation> findById(long id);

    // Retrieve all invitations
    List<Invitation> findAll();

    // Retrieve all invitations for a particular event
    List<Invitation> findByEventId(long eventId);

    // Retrieve all invitations for a particular participant
    List<Invitation> findByParticipantId(long participantId);

    // Update an existing invitation
    Invitation update(Invitation invitation);

    // Delete an invitation by its ID
    boolean deleteById(long id);
}
