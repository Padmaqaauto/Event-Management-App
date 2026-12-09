
package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.exception.DuplicateInvitationException;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.Invitation;
import se.lexicon.eventmanagement.model.InvitationStatus;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.testutil.TestDatabaseSupport;

import se.lexicon.eventmanagement.exception.EventCapacityExceededException;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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
    private JdbcOrganizerRepository organizerRepository;

    private Event savedEvent;
    private Long savedOrganizerId;
    private Participant savedParticipant;
    private Participant savedSecondParticipant;

    @BeforeEach
    void setUp() throws SQLException {
        databaseConnection = TestDatabaseSupport.createDatabaseConnection();

        eventRepository =
                new JdbcEventRepository(databaseConnection);

        participantRepository =
                new JdbcParticipantRepository(databaseConnection);
        organizerRepository =
                new JdbcOrganizerRepository(databaseConnection);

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
                DuplicateInvitationException.class,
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

    @Test
    void updateShouldRejectAcceptanceWhenEventCapacityIsFull() throws SQLException {

        // Arrange
            updateEventCapacity(1);

        Invitation firstInvitation = saveInvitation();

        savedSecondParticipant = createAnotherParticipant();

        Invitation secondInvitation = invitationRepository.save(
                new Invitation(savedEvent, savedSecondParticipant)
        );

        // Accept the first invitation.
        firstInvitation.setStatus(InvitationStatus.ACCEPTED);
        invitationRepository.update(firstInvitation);

        // Attempt to accept the second invitation.
        secondInvitation.setStatus(InvitationStatus.ACCEPTED);

        // Act and Assert
        assertThrows(
                EventCapacityExceededException.class,
                () -> invitationRepository.update(secondInvitation)
        );

        // Verify that the second invitation remains PENDING.
        var found = invitationRepository.findById(secondInvitation.getId());

        assertTrue(found.isPresent());
        assertEquals(
                InvitationStatus.PENDING,
                found.get().getStatus()
        );

        // Verify that only one invitation is accepted.
        long acceptedCount = invitationRepository
                .findByEventId(savedEvent.getId())
                .stream()
                .filter(invitation ->
                        invitation.getStatus() == InvitationStatus.ACCEPTED)
                .count();

        assertEquals(1, acceptedCount);
    }

    @Test
    void updateShouldPreventOverbookingWhenTwoInvitationsAreAcceptedConcurrently()
            throws Exception {

        // Arrange
        updateEventCapacity(1);

        savedSecondParticipant = createAnotherParticipant();

        Invitation firstInvitation = saveInvitation();

        Invitation secondInvitation = invitationRepository.save(
                new Invitation(savedEvent, savedSecondParticipant)
        );

        firstInvitation.setStatus(InvitationStatus.ACCEPTED);
        secondInvitation.setStatus(InvitationStatus.ACCEPTED);

        CountDownLatch startSignal = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {

            Future<Boolean> firstResult = executor.submit(() -> {

                startSignal.await();

                try {
                    invitationRepository.update(firstInvitation);
                    return true;
                } catch (EventCapacityExceededException exception) {
                    return false;
                }
            });

            Future<Boolean> secondResult = executor.submit(() -> {

                startSignal.await();

                try {
                    invitationRepository.update(secondInvitation);
                    return true;
                } catch (EventCapacityExceededException exception) {
                    return false;
                }
            });

            // Release both tasks at approximately the same time.
            startSignal.countDown();

            // Act
            boolean firstAccepted = firstResult.get();
            boolean secondAccepted = secondResult.get();

            // Assert: exactly one acceptance must succeed.
            assertNotEquals(firstAccepted, secondAccepted);

            long acceptedCount = invitationRepository
                    .findByEventId(savedEvent.getId())
                    .stream()
                    .filter(invitation ->
                            invitation.getStatus() == InvitationStatus.ACCEPTED)
                    .count();

            assertEquals(1, acceptedCount);
        }
    }

    // --------------------------------------------------
    // HELPER METHODS
    // --------------------------------------------------

    private void createTestFixtures() throws SQLException {

        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = createOrganizer();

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

    private Participant createAnotherParticipant() {

        IndividualParticipant participant = new IndividualParticipant(
                uniqueEmail(),
                "0701234568",
                "Second",
                "Participant"
        );

        return participantRepository.save(participant);
    }

    private void updateEventCapacity(int capacity) throws SQLException {

        String sql = """
            UPDATE public.event
            SET capacity = ?
            WHERE id = ?
            """;

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, capacity);
            statement.setLong(2, savedEvent.getId());

            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated != 1) {
                throw new SQLException(
                        "Expected to update capacity for event ID "
                                + savedEvent.getId()
                                + ", but updated "
                                + rowsUpdated
                                + " rows."
                );
            }
        }
    }

    // --------------------------------------------------
    // CLEANUP
    // --------------------------------------------------

    @AfterEach
    void cleanUp() throws SQLException {

        if (databaseConnection == null) {
            return;
        }

        Throwable cleanupFailure = null;

        try {
            if (savedEvent != null) {
                eventRepository.deleteById(savedEvent.getId());
            }
        } catch (RuntimeException | Error failure) {
            cleanupFailure = failure;
        }

        try {
            if (savedParticipant != null) {
                participantRepository.deleteById(savedParticipant.getId());
            }
        } catch (RuntimeException | Error failure) {
            if (cleanupFailure == null) {
                cleanupFailure = failure;
            } else {
                cleanupFailure.addSuppressed(failure);
            }
        }

        try {
            if (savedSecondParticipant != null) {
                participantRepository.deleteById(savedSecondParticipant.getId());
            }
        } catch (RuntimeException | Error failure) {
            if (cleanupFailure == null) {
                cleanupFailure = failure;
            } else {
                cleanupFailure.addSuppressed(failure);
            }
        }

        try {
            if (savedOrganizerId != null) {
                String sql = "DELETE FROM public.organizer WHERE id = ?";
                try (Connection connection = databaseConnection.getConnection();
                     PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, savedOrganizerId);
                    statement.executeUpdate();
                }
            }
        } catch (SQLException | RuntimeException | Error failure) {
            if (cleanupFailure == null) {
                cleanupFailure = failure;
            } else {
                cleanupFailure.addSuppressed(failure);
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

    private Organizer createOrganizer() throws SQLException {
        String sql = """
                INSERT INTO public.organizer (name, email)
                VALUES (?, ?)
                RETURNING id
                """;
        String name = "Invitation Repository Test Organizer";
        String email = "invitation-organizer-" + UUID.randomUUID() + "@test.com";

        long organizerId;
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);

            try (var resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Test organizer could not be created.");
                }
                organizerId = resultSet.getLong("id");
            }
        }

        savedOrganizerId = organizerId;
        return organizerRepository.findById(organizerId)
                .orElseThrow(() -> new SQLException(
                        "Created test organizer could not be retrieved."
                ));
    }
}
