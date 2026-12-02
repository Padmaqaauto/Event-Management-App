
package se.lexicon.eventmanagement.repository;

import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;

import java.util.List;
import java.util.Optional;

public interface ParticipantRepository {

    // Save a new individual participant
    IndividualParticipant save(IndividualParticipant participant);

    // Save a new organization participant
    OrganizationParticipant save(OrganizationParticipant participant);

    // Find an individual participant using its Id
    Optional<IndividualParticipant> findIndividualById(long id);

    // Find an organization participant using its Id
    Optional<OrganizationParticipant> findOrganizationById(long id);

    // Retrieve all participants
    List<Participant> findAll();

    // Update an existing individual participant
    IndividualParticipant update(IndividualParticipant participant);

    // Update an existing organization participant
    OrganizationParticipant update(OrganizationParticipant participant);

    // Delete an individual participant by its Id
    boolean deleteIndividualById(long id);

    // Delete an organization participant by its Id
    boolean deleteOrganizationById(long id);
}
