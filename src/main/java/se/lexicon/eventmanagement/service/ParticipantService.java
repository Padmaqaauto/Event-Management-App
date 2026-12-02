
package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.ParticipantRepository;

import java.util.List;
import java.util.Optional;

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

    public IndividualParticipant registerIndividual(
            IndividualParticipant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Individual participant cannot be null."
            );
        }

        return participantRepository.save(participant);
    }

    public OrganizationParticipant registerOrganization(
            OrganizationParticipant participant) {

        if (participant == null) {
            throw new IllegalArgumentException(
                    "Organization participant cannot be null."
            );
        }

        return participantRepository.save(participant);
    }


    public Optional<IndividualParticipant> getIndividualById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Individual participant ID must be greater than zero."
            );
        }

        return participantRepository.findIndividualById(id);
    }

    public Optional<OrganizationParticipant> getOrganizationById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Organization participant ID must be greater than zero."
            );
        }

        return participantRepository.findOrganizationById(id);
    }

    public List<Participant> getAllParticipants() {

        return participantRepository.findAll();
    }

}
