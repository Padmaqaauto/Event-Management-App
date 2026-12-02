package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.OrganizationParticipant;
import se.lexicon.eventmanagement.model.Participant;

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

    private final List<Long> savedIndividualIds = new ArrayList<>();
    private final List<Long> savedOrganizationIds = new ArrayList<>();

    @BeforeEach
    void setUp() {

        DatabaseConfig databaseConfig;

        try {
            databaseConfig = new DatabaseConfig();
        } catch (IllegalStateException exception) {

            if ("Set DB_PASSWORD or configure db.password"
                    .equals(exception.getMessage())) {

                Assumptions.abort(
                        "Skipping JDBC integration test: database password is not configured"
                );
            }

            throw exception;
        }

        databaseConnection = new DatabaseConnection(databaseConfig);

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
        IndividualParticipant saved =
                participantRepository.save(participant);

        savedIndividualIds.add(saved.getId());

        // Assert
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);
        assertEquals(participant.getEmail(), saved.getEmail());
        assertEquals(participant.getPhoneNumber(), saved.getPhoneNumber());
        assertEquals(participant.getFirstName(), saved.getFirstName());
        assertEquals(participant.getLastName(), saved.getLastName());
    }

    @Test
    void saveOrganizationShouldInsertParticipantAndReturnGeneratedId() {

        // Arrange
        OrganizationParticipant participant = createOrganization();

        // Act
        OrganizationParticipant saved =
                participantRepository.save(participant);

        savedOrganizationIds.add(saved.getId());

        // Assert
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);
        assertEquals(participant.getEmail(), saved.getEmail());
        assertEquals(participant.getPhoneNumber(), saved.getPhoneNumber());
        assertEquals(participant.getOrganizationName(),
                saved.getOrganizationName());
        assertEquals(participant.getContactPerson(),
                saved.getContactPerson());
    }

    // --------------------------------------------------
    // FIND BY ID TESTS
    // --------------------------------------------------

    @Test
    void findIndividualByIdShouldReturnParticipantWhenIdExists() {

        // Arrange
        IndividualParticipant saved = saveIndividual();

        // Act
        var found = participantRepository.findIndividualById(saved.getId());

        // Assert
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(saved.getEmail(), found.get().getEmail());
        assertEquals(saved.getFirstName(), found.get().getFirstName());
        assertEquals(saved.getLastName(), found.get().getLastName());
    }

    @Test
    void findOrganizationByIdShouldReturnParticipantWhenIdExists() {

        // Arrange
        OrganizationParticipant saved = saveOrganization();

        // Act
        var found =
                participantRepository.findOrganizationById(saved.getId());

        // Assert
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(saved.getEmail(), found.get().getEmail());
        assertEquals(saved.getOrganizationName(),
                found.get().getOrganizationName());
        assertEquals(saved.getContactPerson(),
                found.get().getContactPerson());
    }

    @Test
    void findIndividualByIdShouldReturnEmptyWhenIdDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        var found =
                participantRepository.findIndividualById(nonExistingId);

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void findOrganizationByIdShouldReturnEmptyWhenIdDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        var found =
                participantRepository.findOrganizationById(nonExistingId);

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
        IndividualParticipant result =
                participantRepository.update(updated);

        // Assert
        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());
        assertEquals("UpdatedFirstName", result.getFirstName());
        assertEquals("UpdatedLastName", result.getLastName());

        // Verify updated values in the database
        var found =
                participantRepository.findIndividualById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("UpdatedFirstName", found.get().getFirstName());
        assertEquals("UpdatedLastName", found.get().getLastName());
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
        OrganizationParticipant result =
                participantRepository.update(updated);

        // Assert
        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());
        assertEquals("UpdatedOrganization",
                result.getOrganizationName());
        assertEquals("UpdatedContactPerson",
                result.getContactPerson());

        // Verify updated values in the database
        var found =
                participantRepository.findOrganizationById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("UpdatedOrganization",
                found.get().getOrganizationName());
        assertEquals("UpdatedContactPerson",
                found.get().getContactPerson());
    }

    @Test
    void updateIndividualShouldThrowExceptionWhenParticipantDoesNotExist() {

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

    @Test
    void updateOrganizationShouldThrowExceptionWhenParticipantDoesNotExist() {

        // Arrange
        OrganizationParticipant participant = new OrganizationParticipant(
                Long.MAX_VALUE,
                uniqueEmail(),
                "0701234567",
                "Test Organization",
                "Test Contact"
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
    void deleteIndividualByIdShouldDeleteExistingParticipant() {

        // Arrange
        IndividualParticipant saved = saveIndividual();

        // Act
        boolean result =
                participantRepository.deleteIndividualById(saved.getId());

        // Assert
        assertTrue(result);

        // Verify deletion
        assertTrue(
                participantRepository.findIndividualById(saved.getId())
                        .isEmpty()
        );
    }

    @Test
    void deleteOrganizationByIdShouldDeleteExistingParticipant() {

        // Arrange
        OrganizationParticipant saved = saveOrganization();

        // Act
        boolean result =
                participantRepository.deleteOrganizationById(saved.getId());

        // Assert
        assertTrue(result);

        // Verify deletion
        assertTrue(
                participantRepository
                        .findOrganizationById(saved.getId())
                        .isEmpty()
        );
    }

    @Test
    void deleteIndividualByIdShouldReturnFalseWhenParticipantDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        boolean result =
                participantRepository.deleteIndividualById(nonExistingId);

        // Assert
        assertFalse(result);
    }

    @Test
    void deleteOrganizationByIdShouldReturnFalseWhenParticipantDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        boolean result =
                participantRepository.deleteOrganizationById(nonExistingId);

        // Assert
        assertFalse(result);
    }

    @Test
    void deleteIndividualByIdShouldThrowExceptionForInvalidId() {

        // Arrange
        long invalidId = 0;

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> participantRepository.deleteIndividualById(invalidId)
        );
    }

    @Test
    void deleteOrganizationByIdShouldThrowExceptionForInvalidId() {

        // Arrange
        long invalidId = 0;

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> participantRepository.deleteOrganizationById(invalidId)
        );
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

        IndividualParticipant saved =
                participantRepository.save(createIndividual());

        savedIndividualIds.add(saved.getId());

        return saved;
    }

    private OrganizationParticipant saveOrganization() {

        OrganizationParticipant saved =
                participantRepository.save(createOrganization());

        savedOrganizationIds.add(saved.getId());

        return saved;
    }

    private String uniqueEmail() {

        return "participant-" + UUID.randomUUID() + "@test.com";
    }

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @AfterEach
    void cleanUp() throws SQLException {

        if (databaseConnection == null) {
            return;
        }

        // Clean up individual participant test records
        String individualSql = """
                DELETE FROM public.individual_participants
                WHERE id = ?
                """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(individualSql)) {

            for (Long id : savedIndividualIds) {
                statement.setLong(1, id);
                statement.executeUpdate();
            }
        }

        // Clean up organization participant test records
        String organizationSql = """
                DELETE FROM public.organization_participants
                WHERE id = ?
                """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(organizationSql)) {

            for (Long id : savedOrganizationIds) {
                statement.setLong(1, id);
                statement.executeUpdate();
            }
        }

        savedIndividualIds.clear();
        savedOrganizationIds.clear();
    }
}
