
package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.exception.DuplicateParticipantException;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.testutil.TestDatabaseSupport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcParticipantRepositoryTest {

    private DatabaseConnection databaseConnection;
    private JdbcParticipantRepository participantRepository;

    private final List<Long> savedParticipantIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        databaseConnection = TestDatabaseSupport.createDatabaseConnection();

        participantRepository =
                new JdbcParticipantRepository(databaseConnection);
    }

    // --------------------------------------------------
    // SAVE TESTS
    // --------------------------------------------------

    @Test
    void saveIndividualShouldInsertParticipantAndReturnGeneratedId() {

        // Arrange
        IndividualParticipant participant = createIndividual();

        // Act
        Participant saved = participantRepository.save(participant);

        savedParticipantIds.add(saved.getId());

        // Assert
        assertNotNull(saved);
        assertInstanceOf(IndividualParticipant.class, saved);
        assertTrue(saved.getId() > 0);

        IndividualParticipant savedIndividual =
                (IndividualParticipant) saved;

        assertEquals(participant.getEmail(), savedIndividual.getEmail());
        assertEquals(participant.getPhoneNumber(), savedIndividual.getPhoneNumber());
        assertEquals(participant.getFirstName(), savedIndividual.getFirstName());
        assertEquals(participant.getLastName(), savedIndividual.getLastName());
    }

    @Test
    void saveOrganizationShouldInsertParticipantAndReturnGeneratedId() {

        // Arrange
        OrganizationParticipant participant = createOrganization();

        // Act
        Participant saved = participantRepository.save(participant);

        savedParticipantIds.add(saved.getId());

        // Assert
        assertNotNull(saved);
        assertInstanceOf(OrganizationParticipant.class, saved);
        assertTrue(saved.getId() > 0);

        OrganizationParticipant savedOrganization =
                (OrganizationParticipant) saved;

        assertEquals(participant.getEmail(), savedOrganization.getEmail());
        assertEquals(participant.getPhoneNumber(), savedOrganization.getPhoneNumber());
        assertEquals(participant.getOrganizationName(),
                savedOrganization.getOrganizationName());
        assertEquals(participant.getContactPerson(),
                savedOrganization.getContactPerson());
    }

    @Test
    void saveShouldRejectDuplicateEmail() {
        IndividualParticipant participant = createIndividual();
        Participant saved = participantRepository.save(participant);
        savedParticipantIds.add(saved.getId());

        IndividualParticipant duplicate = new IndividualParticipant(
                participant.getEmail().toUpperCase(),
                "0707654321",
                "Other",
                "Participant"
        );

        assertThrows(
                DuplicateParticipantException.class,
                () -> participantRepository.save(duplicate)
        );
    }

    @Test
    void existsByEmailShouldFindRegisteredParticipantEmail() {
        IndividualParticipant saved = saveIndividual();

        assertTrue(participantRepository.existsByEmail(saved.getEmail()));
        assertTrue(participantRepository.existsByEmail(
                " " + saved.getEmail().toUpperCase() + " "
        ));
        assertFalse(participantRepository.existsByEmail(uniqueEmail()));
    }

    @Test
    void saveShouldRejectDuplicatePhoneNumber() {
        IndividualParticipant participant = createIndividual();
        Participant saved = participantRepository.save(participant);
        savedParticipantIds.add(saved.getId());

        IndividualParticipant duplicate = new IndividualParticipant(
                uniqueEmail(),
                "+46 070-123-45-67",
                "Other",
                "Participant"
        );

        DuplicateParticipantException exception = assertThrows(
                DuplicateParticipantException.class,
                () -> participantRepository.save(duplicate)
        );
        assertEquals(
                "Participant phone number already exists.",
                exception.getMessage()
        );
    }

    @Test
    void existsByPhoneNumberShouldFindEquivalentFormatting() {
        IndividualParticipant saved = saveIndividual();

        assertTrue(participantRepository.existsByPhoneNumber(
                "+46 (070) 123-45-67"
        ));
        assertFalse(participantRepository.existsByPhoneNumber("0799999999"));
    }

    // --------------------------------------------------
    // FIND BY ID TESTS
    // --------------------------------------------------

    @Test
    void findByIdShouldReturnIndividualParticipantWhenIdExists() {

        // Arrange
        IndividualParticipant saved = saveIndividual();

        // Act
        var found = participantRepository.findById(saved.getId());

        // Assert
        assertTrue(found.isPresent());
        assertInstanceOf(IndividualParticipant.class, found.get());

        IndividualParticipant individual =
                (IndividualParticipant) found.get();

        assertEquals(saved.getId(), individual.getId());
        assertEquals(saved.getEmail(), individual.getEmail());
        assertEquals(saved.getFirstName(), individual.getFirstName());
        assertEquals(saved.getLastName(), individual.getLastName());
    }

    @Test
    void findByIdShouldReturnOrganizationParticipantWhenIdExists() {

        // Arrange
        OrganizationParticipant saved = saveOrganization();

        // Act
        var found = participantRepository.findById(saved.getId());

        // Assert
        assertTrue(found.isPresent());
        assertInstanceOf(OrganizationParticipant.class, found.get());

        OrganizationParticipant organization =
                (OrganizationParticipant) found.get();

        assertEquals(saved.getId(), organization.getId());
        assertEquals(saved.getEmail(), organization.getEmail());
        assertEquals(saved.getOrganizationName(),
                organization.getOrganizationName());
        assertEquals(saved.getContactPerson(),
                organization.getContactPerson());
    }

    @Test
    void findByIdShouldReturnEmptyWhenIdDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        var found = participantRepository.findById(nonExistingId);

        // Assert
        assertTrue(found.isEmpty());
    }

    // --------------------------------------------------
    // FIND ALL TEST
    // --------------------------------------------------

    @Test
    void findAllShouldReturnIndividualAndOrganizationParticipants() {

        // Arrange
        IndividualParticipant individual = saveIndividual();
        OrganizationParticipant organization = saveOrganization();

        // Act
        List<Participant> participants =
                participantRepository.findAll();

        // Assert
        assertNotNull(participants);

        assertTrue(
                participants.stream()
                        .anyMatch(p -> p.getId() == individual.getId()
                                && p instanceof IndividualParticipant)
        );

        assertTrue(
                participants.stream()
                        .anyMatch(p -> p.getId() == organization.getId()
                                && p instanceof OrganizationParticipant)
        );
    }

    // --------------------------------------------------
    // UPDATE TESTS
    // --------------------------------------------------

    @Test
    void updateIndividualShouldModifyExistingParticipant() {

        // Arrange
        IndividualParticipant saved = saveIndividual();

        IndividualParticipant updated = new IndividualParticipant(
                saved.getId(),
                saved.getEmail(),
                saved.getPhoneNumber(),
                "UpdatedFirstName",
                "UpdatedLastName"
        );

        // Act
        Participant result =
                participantRepository.update(updated);

        // Assert
        assertNotNull(result);
        assertInstanceOf(IndividualParticipant.class, result);
        assertEquals(saved.getId(), result.getId());

        IndividualParticipant updatedIndividual =
                (IndividualParticipant) result;

        assertEquals("UpdatedFirstName", updatedIndividual.getFirstName());
        assertEquals("UpdatedLastName", updatedIndividual.getLastName());

        // Verify updated values in the database
        var found = participantRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertInstanceOf(IndividualParticipant.class, found.get());

        IndividualParticipant foundIndividual =
                (IndividualParticipant) found.get();

        assertEquals("UpdatedFirstName", foundIndividual.getFirstName());
        assertEquals("UpdatedLastName", foundIndividual.getLastName());
    }

    @Test
    void updateOrganizationShouldModifyExistingParticipant() {

        // Arrange
        OrganizationParticipant saved = saveOrganization();

        OrganizationParticipant updated = new OrganizationParticipant(
                saved.getId(),
                saved.getEmail(),
                saved.getPhoneNumber(),
                "UpdatedOrganization",
                "UpdatedContactPerson"
        );

        // Act
        Participant result =
                participantRepository.update(updated);

        // Assert
        assertNotNull(result);
        assertInstanceOf(OrganizationParticipant.class, result);
        assertEquals(saved.getId(), result.getId());

        OrganizationParticipant updatedOrganization =
                (OrganizationParticipant) result;

        assertEquals("UpdatedOrganization",
                updatedOrganization.getOrganizationName());
        assertEquals("UpdatedContactPerson",
                updatedOrganization.getContactPerson());

        // Verify updated values in the database
        var found = participantRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertInstanceOf(OrganizationParticipant.class, found.get());

        OrganizationParticipant foundOrganization =
                (OrganizationParticipant) found.get();

        assertEquals("UpdatedOrganization",
                foundOrganization.getOrganizationName());
        assertEquals("UpdatedContactPerson",
                foundOrganization.getContactPerson());
    }

    @Test
    void updateShouldThrowExceptionWhenParticipantDoesNotExist() {

        // Arrange
        IndividualParticipant participant = new IndividualParticipant(
                Long.MAX_VALUE,
                uniqueEmail(),
                "0701234567",
                "Test",
                "Person"
        );

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> participantRepository.update(participant)
        );
    }

    // --------------------------------------------------
    // DELETE TESTS
    // --------------------------------------------------

    @Test
    void deleteByIdShouldDeleteIndividualParticipant() {

        // Arrange
        IndividualParticipant saved = saveIndividual();

        // Act
        boolean result =
                participantRepository.deleteById(saved.getId());

        // Assert
        assertTrue(result);
        assertTrue(
                participantRepository.findById(saved.getId()).isEmpty()
        );

        savedParticipantIds.remove(saved.getId());
    }

    @Test
    void deleteByIdShouldDeleteOrganizationParticipant() {

        // Arrange
        OrganizationParticipant saved = saveOrganization();

        // Act
        boolean result =
                participantRepository.deleteById(saved.getId());

        // Assert
        assertTrue(result);
        assertTrue(
                participantRepository.findById(saved.getId()).isEmpty()
        );

        savedParticipantIds.remove(saved.getId());
    }

    @Test
    void deleteByIdShouldReturnFalseWhenParticipantDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        boolean result =
                participantRepository.deleteById(nonExistingId);

        // Assert
        assertFalse(result);
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private IndividualParticipant createIndividual() {

        return new IndividualParticipant(
                uniqueEmail(),
                "0701234567",
                "TestFirstName",
                "TestLastName"
        );
    }

    private OrganizationParticipant createOrganization() {

        return new OrganizationParticipant(
                uniqueEmail(),
                "0709876543",
                "Test Organization",
                "Test Contact"
        );
    }

    private IndividualParticipant saveIndividual() {

        Participant saved =
                participantRepository.save(createIndividual());

        savedParticipantIds.add(saved.getId());

        return (IndividualParticipant) saved;
    }

    private OrganizationParticipant saveOrganization() {

        Participant saved =
                participantRepository.save(createOrganization());

        savedParticipantIds.add(saved.getId());

        return (OrganizationParticipant) saved;
    }

    private String uniqueEmail() {

        return "participant-" + UUID.randomUUID() + "@test.com";
    }

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @AfterEach
    void cleanUp() throws SQLException {

        if (databaseConnection == null || savedParticipantIds.isEmpty()) {
            return;
        }

        Throwable cleanupFailure = null;
        String sql = "DELETE FROM public.participants WHERE id = ?";

        for (Long id : savedParticipantIds) {
            try (Connection connection = databaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                statement.executeUpdate();
            } catch (SQLException | RuntimeException | Error failure) {
                if (cleanupFailure == null) {
                    cleanupFailure = failure;
                } else {
                    cleanupFailure.addSuppressed(failure);
                }
            }
        }

        if (cleanupFailure instanceof SQLException exception) {
            throw exception;
        }
        if (cleanupFailure instanceof RuntimeException exception) {
            throw exception;
        }
        if (cleanupFailure instanceof Error error) {
            throw error;
        }
    }
}
