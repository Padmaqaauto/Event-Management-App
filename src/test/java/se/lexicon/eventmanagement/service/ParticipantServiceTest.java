
package se.lexicon.eventmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.ParticipantRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ParticipantServiceTest {

    private FakeParticipantRepository participantRepository;
    private ParticipantService participantService;

    @BeforeEach
    void setUp() {

        participantRepository = new FakeParticipantRepository();

        participantService = new ParticipantService(participantRepository);
    }

    // Test 1: Constructor should reject a null repository.
    @Test
    void constructorShouldThrowExceptionWhenRepositoryIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ParticipantService(null)
        );
    }

    // Test 2: Individual registration should reject null.
    @Test
    void registerIndividualShouldThrowExceptionWhenParticipantIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.registerIndividual(null)
        );
    }

    // Test 3: Organization registration should reject null.
    @Test
    void registerOrganizationShouldThrowExceptionWhenParticipantIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.registerOrganization(null)
        );
    }

    // Test 4: Individual registration should save and return the participant.
    @Test
    void registerIndividualShouldSaveParticipant() {

        IndividualParticipant participant = createIndividualParticipant();

        IndividualParticipant result =
                participantService.registerIndividual(participant);

        assertSame(participant, result);
        assertEquals(1, participantRepository.findAll().size());
    }

    // Test 5: Organization registration should save and return the participant.
    @Test
    void registerOrganizationShouldSaveParticipant() {

        OrganizationParticipant participant = createOrganizationParticipant();

        OrganizationParticipant result =
                participantService.registerOrganization(participant);

        assertSame(participant, result);
        assertEquals(1, participantRepository.findAll().size());
    }

    // Test 6: Individual retrieval should reject an invalid ID.
    @Test
    void getIndividualByIdShouldThrowExceptionWhenIdIsInvalid() {

        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.getIndividualById(0)
        );
    }

    // Test 7: Individual retrieval should return the matching participant.
    @Test
    void getIndividualByIdShouldReturnParticipantWhenFound() {

        IndividualParticipant participant = createIndividualParticipant(1L);

        participantRepository.save(participant);

        Optional<IndividualParticipant> result =
                participantService.getIndividualById(1L);

        assertTrue(result.isPresent());
        assertSame(participant, result.get());
    }

    // Test 8: Individual retrieval should return empty when not found.
    @Test
    void getIndividualByIdShouldReturnEmptyWhenParticipantDoesNotExist() {

        Optional<IndividualParticipant> result =
                participantService.getIndividualById(100L);

        assertTrue(result.isEmpty());
    }

    // Test 9: Organization retrieval should reject an invalid ID.
    @Test
    void getOrganizationByIdShouldThrowExceptionWhenIdIsInvalid() {

        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.getOrganizationById(-1)
        );
    }

    // Test 10: Organization retrieval should return the matching participant.
    @Test
    void getOrganizationByIdShouldReturnParticipantWhenFound() {

        OrganizationParticipant participant =
                createOrganizationParticipant(1L);

        participantRepository.save(participant);

        Optional<OrganizationParticipant> result =
                participantService.getOrganizationById(1L);

        assertTrue(result.isPresent());
        assertSame(participant, result.get());
    }

    // Test 11: Organization retrieval should return empty when not found.
    @Test
    void getOrganizationByIdShouldReturnEmptyWhenParticipantDoesNotExist() {

        Optional<OrganizationParticipant> result =
                participantService.getOrganizationById(100L);

        assertTrue(result.isEmpty());
    }

    // Test 12: All participants should be returned.
    @Test
    void getAllParticipantsShouldReturnBothParticipantTypes() {

        IndividualParticipant individual = createIndividualParticipant();

        OrganizationParticipant organization =
                createOrganizationParticipant();

        participantRepository.save(individual);
        participantRepository.save(organization);

        List<Participant> result =
                participantService.getAllParticipants();

        assertEquals(2, result.size());
        assertTrue(result.contains(individual));
        assertTrue(result.contains(organization));
    }

    // Helper method to create a valid individual participant.
    private IndividualParticipant createIndividualParticipant() {

        return new IndividualParticipant(
                "john@example.com",
                "+46701234567",
                "John",
                "Doe"
        );
    }

    // Helper method to create an individual participant with an existing ID.
    private IndividualParticipant createIndividualParticipant(long id) {

        return new IndividualParticipant(
                id,
                "john@example.com",
                "+46701234567",
                "John",
                "Doe"
        );
    }

    // Helper method to create a valid organization participant.
    private OrganizationParticipant createOrganizationParticipant() {

        return new OrganizationParticipant(
                "company@example.com",
                "+46701234567",
                "ABC Company",
                "Jane Smith"
        );
    }

    // Helper method to create an organization participant with an existing ID.
    private OrganizationParticipant createOrganizationParticipant(long id) {

        return new OrganizationParticipant(
                id,
                "company@example.com",
                "+46701234567",
                "ABC Company",
                "Jane Smith"
        );
    }

    // Fake repository used instead of the real JDBC repository.
    private static class FakeParticipantRepository
            implements ParticipantRepository {

        private final List<IndividualParticipant> individuals =
                new ArrayList<>();

        private final List<OrganizationParticipant> organizations =
                new ArrayList<>();

        @Override
        public IndividualParticipant save(IndividualParticipant participant) {

            individuals.add(participant);
            return participant;
        }

        @Override
        public OrganizationParticipant save(OrganizationParticipant participant) {

            organizations.add(participant);
            return participant;
        }

        @Override
        public Optional<IndividualParticipant> findIndividualById(long id) {

            return individuals.stream()
                    .filter(participant -> participant.getId() == id)
                    .findFirst();
        }

        @Override
        public Optional<OrganizationParticipant> findOrganizationById(long id) {

            return organizations.stream()
                    .filter(participant -> participant.getId() == id)
                    .findFirst();
        }

        @Override
        public List<Participant> findAll() {

            List<Participant> participants = new ArrayList<>();

            participants.addAll(individuals);
            participants.addAll(organizations);

            return participants;
        }

        @Override
        public IndividualParticipant update(IndividualParticipant participant) {

            throw new UnsupportedOperationException(
                    "Update is not required in these service tests."
            );
        }

        @Override
        public OrganizationParticipant update(OrganizationParticipant participant) {

            throw new UnsupportedOperationException(
                    "Update is not required in these service tests."
            );
        }

        @Override
        public boolean deleteIndividualById(long id) {

            throw new UnsupportedOperationException(
                    "Delete is not required in these service tests."
            );
        }

        @Override
        public boolean deleteOrganizationById(long id) {

            throw new UnsupportedOperationException(
                    "Delete is not required in these service tests."
            );
        }
    }
}
