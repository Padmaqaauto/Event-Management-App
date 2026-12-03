
package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.ParticipantRepository;

import java.util.List;
import java.util.Optional;

/**
 * Handles participant registration and management.
 */
public class ParticipantService {

    private final ParticipantRepository participantRepository;

    public ParticipantService(ParticipantRepository participantRepository) {

        if (participantRepository == null) {
            throw new IllegalArgumentException(
                    "participantRepository cannot be null."
            );
        }

        this.participantRepository = participantRepository;
    }

    // --------------------------------------------------
    // REGISTRATION
    // --------------------------------------------------

    public Participant registerParticipant(Participant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Participant cannot be null."
            );
        }

        return participantRepository.save(participant);
    }

    // --------------------------------------------------
    // RETRIEVAL
    // --------------------------------------------------

    public Optional<Participant> getParticipantById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        return participantRepository.findById(id);
    }

    public List<Participant> getAllParticipants() {

        return participantRepository.findAll();
    }

    // --------------------------------------------------
    // UPDATE
    // --------------------------------------------------

    public Participant updateParticipant(Participant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Participant cannot be null."
            );
        }

        return participantRepository.update(participant);
    }

    // --------------------------------------------------
    // DELETE
    // --------------------------------------------------

    public boolean deleteParticipant(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        return participantRepository.deleteById(id);
    }
}
