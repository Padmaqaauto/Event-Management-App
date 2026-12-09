
package se.lexicon.eventmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.exception.DuplicateParticipantException;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.ParticipantRepository;
import se.lexicon.eventmanagement.validation.PhoneNumberNormalizer;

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

    @Test
    void constructorShouldThrowExceptionWhenRepositoryIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ParticipantService(null)
        );
    }

    @Test
    void registerParticipantShouldThrowExceptionWhenParticipantIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.registerParticipant(null)
        );
    }

    @Test
    void registerIndividualShouldSaveParticipant() {
        IndividualParticipant participant = createIndividualParticipant();

        Participant result =
                participantService.registerParticipant(participant);

        assertSame(participant, result);
        assertEquals(1, participantRepository.findAll().size());
    }

    @Test
    void registerOrganizationShouldSaveParticipant() {
        OrganizationParticipant participant = createOrganizationParticipant();

        Participant result =
                participantService.registerParticipant(participant);

        assertSame(participant, result);
        assertEquals(1, participantRepository.findAll().size());
    }

    @Test
    void registerParticipantShouldRejectExistingEmailWithoutSaving() {
        Participant existing = createIndividualParticipant();
        participantRepository.save(existing);
        Participant duplicate = new IndividualParticipant(
                "  " + existing.getEmail().toUpperCase() + "  ",
                "+46 070 000 00 00",
                "Another",
                "Person"
        );

        DuplicateParticipantException exception = assertThrows(
                DuplicateParticipantException.class,
                () -> participantService.registerParticipant(duplicate)
        );

        assertEquals("Participant email already exists.", exception.getMessage());
        assertEquals(1, participantRepository.findAll().size());
    }

    @Test
    void registerParticipantShouldRejectExistingPhoneWithoutSaving() {
        Participant existing = createIndividualParticipant();
        participantRepository.save(existing);
        Participant duplicate = new IndividualParticipant(
                "another@example.com",
                "+46 (070) 123-45-67",
                "Another",
                "Person"
        );

        DuplicateParticipantException exception = assertThrows(
                DuplicateParticipantException.class,
                () -> participantService.registerParticipant(duplicate)
        );

        assertEquals(
                "Participant phone number already exists.",
                exception.getMessage()
        );
        assertEquals(1, participantRepository.findAll().size());
    }

    @Test
    void ensurePhoneNumberIsAvailableRejectsInvalidDigitCount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.ensurePhoneNumberIsAvailable(
                        "070123456"
                )
        );
        assertTrue(participantRepository.findAll().isEmpty());
    }

    @Test
    void getParticipantByIdShouldThrowExceptionWhenIdIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.getParticipantById(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.getParticipantById(-1)
        );
    }

    @Test
    void getParticipantByIdShouldReturnIndividualWhenFound() {
        IndividualParticipant participant =
                createIndividualParticipant(1L);

        participantRepository.save(participant);

        Optional<Participant> result =
                participantService.getParticipantById(1L);

        assertTrue(result.isPresent());
        assertSame(participant, result.get());
        assertInstanceOf(IndividualParticipant.class, result.get());
    }

    @Test
    void getParticipantByIdShouldReturnOrganizationWhenFound() {
        OrganizationParticipant participant =
                createOrganizationParticipant(2L);

        participantRepository.save(participant);

        Optional<Participant> result =
                participantService.getParticipantById(2L);

        assertTrue(result.isPresent());
        assertSame(participant, result.get());
        assertInstanceOf(OrganizationParticipant.class, result.get());
    }

    @Test
    void getParticipantByIdShouldReturnEmptyWhenParticipantDoesNotExist() {
        Optional<Participant> result =
                participantService.getParticipantById(100L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllParticipantsShouldReturnBothParticipantTypes() {
        IndividualParticipant individual =
                createIndividualParticipant(1L);

        OrganizationParticipant organization =
                createOrganizationParticipant(2L);

        participantRepository.save(individual);
        participantRepository.save(organization);

        List<Participant> result =
                participantService.getAllParticipants();

        assertEquals(2, result.size());
        assertTrue(result.contains(individual));
        assertTrue(result.contains(organization));
    }

    @Test
    void updateParticipantShouldThrowExceptionWhenParticipantIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.updateParticipant(null)
        );
    }

    @Test
    void updateParticipantShouldRejectUnpersistedParticipant() {
        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.updateParticipant(
                        createIndividualParticipant()
                )
        );
        assertTrue(participantRepository.findAll().isEmpty());
    }

    @Test
    void updateParticipantShouldUpdateIndividual() {
        IndividualParticipant participant =
                createIndividualParticipant(1L);

        participantRepository.save(participant);

        IndividualParticipant updated = new IndividualParticipant(
                1L,
                "john.updated@example.com",
                "+46 070 123 45 67",
                "Updated",
                "Person"
        );

        Participant result =
                participantService.updateParticipant(updated);

        assertSame(updated, result);
        assertEquals(
                "john.updated@example.com",
                participantRepository.findById(1L).get().getEmail()
        );
    }

    @Test
    void updateParticipantShouldRejectInvalidPhoneNumber() {
        participantRepository.save(createIndividualParticipant(1L));
        IndividualParticipant invalidUpdate = new IndividualParticipant(
                1L,
                "john1@example.com",
                "070123456",
                "Updated",
                "Person"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.updateParticipant(invalidUpdate)
        );
        assertEquals(
                "+46 070 123 45 67",
                participantRepository.findById(1L).orElseThrow()
                        .getPhoneNumber()
        );
    }

    @Test
    void updateParticipantShouldUpdateOrganization() {
        OrganizationParticipant participant =
                createOrganizationParticipant(2L);

        participantRepository.save(participant);

        OrganizationParticipant updated = new OrganizationParticipant(
                2L,
                "company.updated@example.com",
                "+46 070 123 45 67",
                "Updated Company",
                "Updated Contact"
        );

        Participant result =
                participantService.updateParticipant(updated);

        assertSame(updated, result);

        OrganizationParticipant stored =
                (OrganizationParticipant)
                        participantRepository.findById(2L).get();

        assertEquals("Updated Company", stored.getOrganizationName());
        assertEquals("Updated Contact", stored.getContactPerson());
    }

    @Test
    void deleteParticipantShouldThrowExceptionWhenIdIsInvalid() {
        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.deleteParticipant(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> participantService.deleteParticipant(-1)
        );
    }

    @Test
    void deleteParticipantShouldDeleteExistingParticipant() {
        IndividualParticipant participant =
                createIndividualParticipant(1L);

        participantRepository.save(participant);

        boolean result = participantService.deleteParticipant(1L);

        assertTrue(result);
        assertTrue(participantRepository.findById(1L).isEmpty());
    }

    @Test
    void deleteParticipantShouldReturnFalseWhenParticipantDoesNotExist() {
        boolean result = participantService.deleteParticipant(100L);

        assertFalse(result);
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private IndividualParticipant createIndividualParticipant() {
        return new IndividualParticipant(
                "john@example.com",
                "+46 070 123 45 67",
                "John",
                "Doe"
        );
    }

    private IndividualParticipant createIndividualParticipant(long id) {
        return new IndividualParticipant(
                id,
                "john" + id + "@example.com",
                "+46 070 123 45 67",
                "John",
                "Doe"
        );
    }

    private OrganizationParticipant createOrganizationParticipant() {
        return new OrganizationParticipant(
                "company@example.com",
                "+46 070 123 45 67",
                "ABC Company",
                "Jane Smith"
        );
    }

    private OrganizationParticipant createOrganizationParticipant(long id) {
        return new OrganizationParticipant(
                id,
                "company" + id + "@example.com",
                "+46 070 123 45 67",
                "ABC Company",
                "Jane Smith"
        );
    }

    // --------------------------------------------------
    // FAKE REPOSITORY
    // --------------------------------------------------

    private static class FakeParticipantRepository
            implements ParticipantRepository {

        private final List<Participant> participants = new ArrayList<>();

        @Override
        public Participant save(Participant participant) {
            participants.add(participant);
            return participant;
        }

        @Override
        public boolean existsByEmail(String email) {
            return participants.stream()
                    .anyMatch(participant ->
                            participant.getEmail().equalsIgnoreCase(email.strip())
                    );
        }

        @Override
        public boolean existsByPhoneNumber(String phoneNumber) {
            return participants.stream()
                    .anyMatch(participant ->
                            PhoneNumberNormalizer.normalize(
                                    participant.getPhoneNumber()
                            ).equals(PhoneNumberNormalizer.normalize(phoneNumber))
                    );
        }

        @Override
        public Optional<Participant> findById(long id) {
            return participants.stream()
                    .filter(participant -> participant.getId() == id)
                    .findFirst();
        }

        @Override
        public List<Participant> findAll() {
            return new ArrayList<>(participants);
        }

        @Override
        public Participant update(Participant participant) {
            for (int i = 0; i < participants.size(); i++) {
                if (participants.get(i).getId() == participant.getId()) {
                    participants.set(i, participant);
                    return participant;
                }
            }

            throw new IllegalArgumentException(
                    "Participant does not exist."
            );
        }

        @Override
        public boolean deleteById(long id) {
            return participants.removeIf(
                    participant -> participant.getId() == id
            );
        }
    }
}
