
package se.lexicon.eventmanagement.repository;

import se.lexicon.eventmanagement.model.Participant;

import java.util.List;
import java.util.Optional;

public interface ParticipantRepository {

    // Save a new participant
    Participant save(Participant participant);

    // Find a participant using its ID
    Optional<Participant> findById(long id);

    // Check whether an email address is already registered
    boolean existsByEmail(String email);

    // Check whether a phone number is already registered
    boolean existsByPhoneNumber(String phoneNumber);

    // Retrieve all participants
    List<Participant> findAll();

    // Update an existing participant
    Participant update(Participant participant);

    // Delete a participant by its ID
    boolean deleteById(long id);
}
