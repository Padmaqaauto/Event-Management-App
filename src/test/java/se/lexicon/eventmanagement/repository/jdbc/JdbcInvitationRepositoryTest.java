
package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.Invitation;
import se.lexicon.eventmanagement.model.InvitationStatus;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.repository.EventRepository;
import se.lexicon.eventmanagement.repository.ParticipantRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcInvitationRepositoryTest {

    private DatabaseConnection databaseConnection;

    private JdbcEventRepository eventRepository;
    private JdbcParticipantRepository participantRepository;
    private JdbcInvitationRepository invitationRepository;

    private Event savedEvent;
    private Participant savedParticipant;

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

        eventRepository =
                new JdbcEventRepository(databaseConnection);

        participantRepository =
                new JdbcParticipantRepository(databaseConnection);

        invitationRepository = new JdbcInvitationRepository(
                databaseConnection,
                eventRepository,
                participantRepository
        );

        createTestFixtures();
    }

    // --------------------------------------------------
    // SAVE TESTS
    // --------------------------------------------------

    @Test
    void saveShouldInsertInvitationAndReturnGeneratedValues() {

        // Arrange
        Invitation invitation =
                new Invitation(savedEvent, savedParticipant);

        // Act
        Invitation saved = invitationRepository.save(invitation);

        // Assert
        assertNotNull(saved);
        assertTrue(saved.getId() > 0);

        assertEquals(savedEvent.getId(), saved.getEvent().getId());
        assertEquals(savedParticipant.getId(),
                saved.getParticipant().getId());

        assertEquals(InvitationStatus.PENDING, saved.getStatus());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void saveShouldThrowExceptionWhenInvitationIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.save(null)
        );
    }

    @Test
    void saveShouldThrowExceptionWhenDuplicateInvitationExists() {

        // Arrange
        Invitation invitation =
                new Invitation(savedEvent, savedParticipant);

        invitationRepository.save(invitation);

        // Act and Assert
        assertThrows(
                IllegalStateException.class,
                () -> invitationRepository.save(invitation)
        );
    }

    // --------------------------------------------------
    // FIND BY ID TESTS
    // --------------------------------------------------

    @Test
    void findByIdShouldReturnInvitationWhenIdExists() {

        // Arrange
        Invitation saved = saveInvitation();

        // Act
        var found = invitationRepository.findById(saved.getId());

        // Assert
        assertTrue(found.isPresent());

        Invitation invitation = found.get();

        assertEquals(saved.getId(), invitation.getId());
        assertEquals(savedEvent.getId(),
                invitation.getEvent().getId());
        assertEquals(savedParticipant.getId(),
                invitation.getParticipant().getId());
        assertEquals(InvitationStatus.PENDING,
                invitation.getStatus());
        assertNotNull(invitation.getCreatedAt());
    }

    @Test
    void findByIdShouldReturnEmptyWhenInvitationDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        var found = invitationRepository.findById(nonExistingId);

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void findByIdShouldThrowExceptionForInvalidId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.findById(0)
        );
    }

    // --------------------------------------------------
    // FIND ALL TEST
    // --------------------------------------------------

    @Test
    void findAllShouldReturnSavedInvitation() {

        // Arrange
        Invitation saved = saveInvitation();

        // Act
        var invitations = invitationRepository.findAll();

        // Assert
        assertNotNull(invitations);

        assertTrue(
                invitations.stream()
                        .anyMatch(invitation ->
                                invitation.getId() == saved.getId())
        );
    }

    // --------------------------------------------------
    // FIND BY EVENT ID TESTS
    // --------------------------------------------------

    @Test
    void findByEventIdShouldReturnInvitationsForEvent() {

        // Arrange
        Invitation saved = saveInvitation();

        // Act
        var invitations =
                invitationRepository.findByEventId(savedEvent.getId());

        // Assert
        assertFalse(invitations.isEmpty());

        assertTrue(
                invitations.stream()
                        .anyMatch(invitation ->
                                invitation.getId() == saved.getId())
        );

        assertTrue(
                invitations.stream()
                        .allMatch(invitation ->
                                invitation.getEvent().getId()
                                        == savedEvent.getId())
        );
    }

    @Test
    void findByEventIdShouldReturnEmptyListWhenNoInvitationsExist() {

        // Act
        var invitations =
                invitationRepository.findByEventId(savedEvent.getId());

        // Assert
        assertTrue(invitations.isEmpty());
    }

    @Test
    void findByEventIdShouldThrowExceptionForInvalidId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.findByEventId(0)
        );
    }

    // --------------------------------------------------
    // FIND BY PARTICIPANT ID TESTS
    // --------------------------------------------------

    @Test
    void findByParticipantIdShouldReturnInvitationsForParticipant() {

        // Arrange
        Invitation saved = saveInvitation();

        // Act
        var invitations = invitationRepository.findByParticipantId(
                savedParticipant.getId()
        );

        // Assert
        assertFalse(invitations.isEmpty());

        assertTrue(
                invitations.stream()
                        .anyMatch(invitation ->
                                invitation.getId() == saved.getId())
        );

        assertTrue(
                invitations.stream()
                        .allMatch(invitation ->
                                invitation.getParticipant().getId()
                                        == savedParticipant.getId())
        );
    }

    @Test
    void findByParticipantIdShouldReturnEmptyListWhenNoInvitationsExist() {

        // Act
        var invitations = invitationRepository.findByParticipantId(
                savedParticipant.getId()
        );

        // Assert
        assertTrue(invitations.isEmpty());
    }

    @Test
    void findByParticipantIdShouldThrowExceptionForInvalidId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.findByParticipantId(0)
        );
    }

    // --------------------------------------------------
    // UPDATE TESTS
    // --------------------------------------------------

    @Test
    void updateShouldModifyInvitationStatus() {

        // Arrange
        Invitation saved = saveInvitation();

        saved.setStatus(InvitationStatus.ACCEPTED);

        // Act
        Invitation updated = invitationRepository.update(saved);

        // Assert
        assertNotNull(updated);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(InvitationStatus.ACCEPTED, updated.getStatus());

        assertEquals(savedEvent.getId(),
                updated.getEvent().getId());

        assertEquals(savedParticipant.getId(),
                updated.getParticipant().getId());

        // Verify updated status in the database
        var found = invitationRepository.findById(saved.getId());

        assertTrue(found.isPresent());

        assertEquals(
                InvitationStatus.ACCEPTED,
                found.get().getStatus()
        );
    }

    @Test
    void updateShouldThrowExceptionWhenInvitationIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.update(null)
        );
    }

    @Test
    void updateShouldThrowExceptionWhenInvitationDoesNotExist() {

        // Arrange
        Invitation invitation = new Invitation(
                Long.MAX_VALUE,
                savedEvent,
                savedParticipant,
                InvitationStatus.ACCEPTED,
                LocalDateTime.now()
        );

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.update(invitation)
        );
    }

    @Test
    void updateShouldThrowExceptionForInvalidInvitationId() {

        // Arrange
        Invitation invitation =
                new Invitation(savedEvent, savedParticipant);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.update(invitation)
        );
    }

    // --------------------------------------------------
    // DELETE TESTS
    // --------------------------------------------------

    @Test
    void deleteByIdShouldDeleteExistingInvitation() {

        // Arrange
        Invitation saved = saveInvitation();

        // Act
        boolean result =
                invitationRepository.deleteById(saved.getId());

        // Assert
        assertTrue(result);

        assertTrue(
                invitationRepository.findById(saved.getId()).isEmpty()
        );
    }

    @Test
    void deleteByIdShouldReturnFalseWhenInvitationDoesNotExist() {

        // Arrange
        long nonExistingId = Long.MAX_VALUE;

        // Act
        boolean result =
                invitationRepository.deleteById(nonExistingId);

        // Assert
        assertFalse(result);
    }

    @Test
    void deleteByIdShouldThrowExceptionForInvalidId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> invitationRepository.deleteById(0)
        );
    }

    // --------------------------------------------------
    // CONSTRUCTOR TESTS
    // --------------------------------------------------

    @Test
    void constructorShouldThrowExceptionWhenDatabaseConnectionIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new JdbcInvitationRepository(
                        null,
                        eventRepository,
                        participantRepository
                )
        );
    }

    @Test
    void constructorShouldThrowExceptionWhenEventRepositoryIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new JdbcInvitationRepository(
                        databaseConnection,
                        null,
                        participantRepository
                )
        );
    }

    @Test
    void constructorShouldThrowExceptionWhenParticipantRepositoryIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new JdbcInvitationRepository(
                        databaseConnection,
                        eventRepository,
                        null
                )
        );
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private void createTestFixtures() {

        LocalDateTime now = LocalDateTime.now();

        // Use the existing organizer record with ID 1
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                now,
                now
        );

        // Create a unique event for this test
        Event event = new Event(
                "Invitation Test Event " + UUID.randomUUID(),
                "Testing invitation repository",
                now.plusDays(30),
                now.plusDays(30).plusHours(2),
                "Malmo",
                20,
                organizer
        );

        savedEvent = eventRepository.save(event);

        // Create a unique participant for this test
        IndividualParticipant participant =
                new IndividualParticipant(
                        uniqueEmail(),
                        "0701234567",
                        "TestFirstName",
                        "TestLastName"
                );

        savedParticipant =
                participantRepository.save(participant);
    }

    private Invitation saveInvitation() {

        Invitation invitation =
                new Invitation(savedEvent, savedParticipant);

        return invitationRepository.save(invitation);
    }

    private String uniqueEmail() {

        return "invitation-" + UUID.randomUUID() + "@test.com";
    }

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @AfterEach
    void cleanUp() throws SQLException {

        if (databaseConnection == null) {
            return;
        }

        // Delete the test event first.
        // ON DELETE CASCADE removes its invitations.
        if (savedEvent != null) {

            eventRepository.deleteById(savedEvent.getId());
        }

        // Delete the test participant.
        // ON DELETE CASCADE also removes any remaining invitations.
        if (savedParticipant != null) {

            participantRepository.deleteById(savedParticipant.getId());
        }
    }
}
