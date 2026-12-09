
package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.exception.DuplicateParticipantException;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.ParticipantRepository;
import se.lexicon.eventmanagement.validation.EmailAddressValidator;
import se.lexicon.eventmanagement.validation.PhoneNumberNormalizer;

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

        ensureEmailIsAvailable(participant.getEmail());
        ensurePhoneNumberIsAvailable(participant.getPhoneNumber());
        return participantRepository.save(participant);
    }

    public void ensurePhoneNumberIsAvailable(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        String normalizedPhoneNumber = phoneNumber.strip();
        if (normalizedPhoneNumber.length() > 40) {
            throw new IllegalArgumentException(
                    "Phone number cannot exceed 40 characters."
            );
        }
        String comparisonValue =
                PhoneNumberNormalizer.normalize(normalizedPhoneNumber);
        if (participantRepository.existsByPhoneNumber(comparisonValue)) {
            throw new DuplicateParticipantException(
                    "Participant phone number already exists.", null
            );
        }
    }

    public void ensureEmailIsAvailable(String email) {
        String normalizedEmail = EmailAddressValidator.normalize(
                email,
                "Email"
        );
        if (participantRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateParticipantException(
                    "Participant email already exists.", null
            );
        }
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

        if (participant.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Participant ID must be greater than zero."
            );
        }

        PhoneNumberNormalizer.normalize(participant.getPhoneNumber());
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
