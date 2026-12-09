
package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.exception.EventCapacityExceededException;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.IndividualParticipant;
import se.lexicon.eventmanagement.model.Invitation;
import se.lexicon.eventmanagement.model.InvitationStatus;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.model.Participant;
import se.lexicon.eventmanagement.testutil.TestDatabaseSupport;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcEventRepositoryTest {

    private DatabaseConnection databaseConnection;
    private JdbcEventRepository eventRepository;
    private JdbcOrganizerRepository organizerRepository;
    private JdbcParticipantRepository participantRepository;
    private Organizer savedOrganizer;
    private Long savedOrganizerId;
    private Event savedEvent;
    private final List<Long> savedParticipantIds = new ArrayList<>();

    @BeforeEach
    void setUp() throws SQLException {
        databaseConnection = TestDatabaseSupport.createDatabaseConnection();
        eventRepository = new JdbcEventRepository(databaseConnection);
        organizerRepository = new JdbcOrganizerRepository(databaseConnection);
        participantRepository = new JdbcParticipantRepository(databaseConnection);
        savedOrganizer = createOrganizer();
    }

    @Test
    void saveShouldInsertEventAndReturnGeneratedValues() {

        // Arrange: Create a new event
        Event event = new Event(
                "JUnit Integration Test Event",
                "Testing JDBC event insertion",
                LocalDateTime.of(2027, 1, 15, 10, 0),
                LocalDateTime.of(2027, 1, 15, 12, 0),
                "Malmo",
                20,
                savedOrganizer
        );

        // Act: Save the event in PostgreSQL
        savedEvent = eventRepository.save(event);

        // Assert: Verify the returned event
        assertNotNull(savedEvent);
        assertTrue(savedEvent.getId() > 0);
        assertEquals("JUnit Integration Test Event", savedEvent.getTitle());
        assertEquals(20, savedEvent.getCapacity());
        assertNotNull(savedEvent.getCreatedAt());
        assertNotNull(savedEvent.getUpdatedAt());
    }


    @Test
    void findByIdShouldReturnEventWhenIdExists() {

        // Arrange: Create and save an event
        Event event = new Event(
                "Find Event Test",
                "Testing event retrieval by ID",
                LocalDateTime.of(2027, 2, 10, 10, 0),
                LocalDateTime.of(2027, 2, 10, 12, 0),
                "Malmo",
                25,
                savedOrganizer
        );

        savedEvent = eventRepository.save(event);

        // Act: Retrieve the saved event using its generated ID
        var foundEvent = eventRepository.findById(savedEvent.getId());

        // Assert: Verify the retrieved event
        assertTrue(foundEvent.isPresent());
        assertEquals(savedEvent.getId(), foundEvent.get().getId());
        assertEquals("Find Event Test", foundEvent.get().getTitle());
        assertEquals(25, foundEvent.get().getCapacity());

        // Verify the organizer details
        assertEquals(savedOrganizer.getName(), foundEvent.get().getOrganizer().getName());
    }

    @Test
    void findByIdShouldReturnEmptyWhenIdDoesNotExist() {

        // Arrange: Use an ID that should not exist
        long nonExistingId = Long.MAX_VALUE;

        // Act: Search for the event
        var foundEvent = eventRepository.findById(nonExistingId);

        // Assert: Verify that no event was found
        assertTrue(foundEvent.isEmpty());
    }


    @Test
    void findAllShouldReturnAllEvents() {

        // Arrange: Create and save a test event
        Event event = new Event(
                "Find All Test Event",
                "Testing retrieval of all events",
                LocalDateTime.of(2027, 3, 10, 10, 0),
                LocalDateTime.of(2027, 3, 10, 12, 0),
                "Malmo",
                30,
                savedOrganizer
        );

        savedEvent = eventRepository.save(event);

        // Act: Retrieve all events
        var events = eventRepository.findAll();

        // Assert: Verify the returned list
        assertNotNull(events);
        assertFalse(events.isEmpty());

        // Verify that our saved event is present
        assertTrue(
                events.stream()
                        .anyMatch(foundEvent -> foundEvent.getId() == savedEvent.getId())
        );

        // Verify the organizer details of the saved event
        Event foundEvent = events.stream()
                .filter(e -> e.getId() == savedEvent.getId())
                .findFirst()
                .orElseThrow();

        assertEquals("Find All Test Event", foundEvent.getTitle());
        assertEquals(savedOrganizer.getName(), foundEvent.getOrganizer().getName());
    }


    @Test
    void updateShouldModifyExistingEvent() {

        // Arrange: Create and save the original event
        Event originalEvent = new Event(
                "Original Event Title",
                "Original description",
                LocalDateTime.of(2027, 4, 10, 10, 0),
                LocalDateTime.of(2027, 4, 10, 12, 0),
                "Malmo",
                20,
                savedOrganizer
        );

        savedEvent = eventRepository.save(originalEvent);

        // Arrange: Create an updated event using the same database ID
        Event updatedEvent = new Event(
                savedEvent.getId(),
                "Updated Event Title",
                "Updated description",
                LocalDateTime.of(2027, 4, 10, 11, 0),
                LocalDateTime.of(2027, 4, 10, 13, 0),
                "Lund",
                35,
                savedOrganizer,
                savedEvent.getCreatedAt(),
                savedEvent.getUpdatedAt()
        );

        // Act: Update the event in PostgreSQL
        Event result = eventRepository.update(updatedEvent);

        // Assert: Verify updated event details
        assertNotNull(result);
        assertEquals(savedEvent.getId(), result.getId());
        assertEquals("Updated Event Title", result.getTitle());
        assertEquals("Updated description", result.getDescription());
        assertEquals("Lund", result.getLocation());
        assertEquals(35, result.getCapacity());

        // Verify timestamps
        assertEquals(savedEvent.getCreatedAt(), result.getCreatedAt());
        assertFalse(result.getUpdatedAt().isBefore(savedEvent.getUpdatedAt()));
    }

    @Test
    void updateShouldRejectCapacityBelowAcceptedParticipants() {
        Event initialEvent = new Event(
                "Capacity Reduction Test",
                "Testing accepted participant capacity",
                LocalDateTime.of(2027, 4, 10, 10, 0),
                LocalDateTime.of(2027, 4, 10, 12, 0),
                "Malmo",
                2,
                savedOrganizer
        );
        savedEvent = eventRepository.save(initialEvent);

        JdbcInvitationRepository invitationRepository =
                new JdbcInvitationRepository(
                        databaseConnection,
                        eventRepository,
                        participantRepository
                );
        for (int i = 1; i <= 2; i++) {
            Participant participant = participantRepository.save(
                    new IndividualParticipant(
                            "capacity-" + UUID.randomUUID() + "@test.com",
                            "07" + String.format(
                                    "%08d",
                                    Math.floorMod(
                                            UUID.randomUUID()
                                                    .getMostSignificantBits(),
                                            100_000_000L
                                    )
                            ),
                            "Test",
                            "Participant"
                    )
            );
            savedParticipantIds.add(participant.getId());

            Invitation invitation = invitationRepository.save(
                    new Invitation(savedEvent, participant)
            );
            invitation.setStatus(InvitationStatus.ACCEPTED);
            invitationRepository.update(invitation);
        }

        Event reducedCapacity = new Event(
                savedEvent.getId(),
                savedEvent.getTitle(),
                savedEvent.getDescription(),
                savedEvent.getStartDateTime(),
                savedEvent.getEndDateTime(),
                savedEvent.getLocation(),
                1,
                savedOrganizer,
                savedEvent.getCreatedAt(),
                savedEvent.getUpdatedAt()
        );

        assertThrows(
                EventCapacityExceededException.class,
                () -> eventRepository.update(reducedCapacity)
        );
        assertEquals(
                2,
                eventRepository.findById(savedEvent.getId())
                        .orElseThrow()
                        .getCapacity()
        );
    }



    @Test
    void updateShouldThrowExceptionWhenEventDoesNotExist() {

        LocalDateTime now = LocalDateTime.now();

        // Arrange: Create an event with an ID that does not exist
        Event nonExistingEvent = new Event(
                Long.MAX_VALUE,
                "Non-existing Event",
                "Testing update for a missing event",
                LocalDateTime.of(2027, 5, 10, 10, 0),
                LocalDateTime.of(2027, 5, 10, 12, 0),
                "Malmo",
                20,
                savedOrganizer,
                now,
                now
        );

        // Act and Assert: Verify that the expected exception is thrown
        assertThrows(
                IllegalArgumentException.class,
                () -> eventRepository.update(nonExistingEvent)
        );
    }


    @Test
    void deleteByIdShouldDeleteExistingEvent() {

        // Arrange: Create and save an event
        Event event = new Event(
                "Delete Test Event",
                "Testing event deletion",
                LocalDateTime.of(2027, 6, 10, 10, 0),
                LocalDateTime.of(2027, 6, 10, 12, 0),
                "Malmo",
                20,
                savedOrganizer
        );

        savedEvent = eventRepository.save(event);

        // Act: Delete the saved event
        boolean result = eventRepository.deleteById(savedEvent.getId());

        // Assert: Verify deletion was successful
        assertTrue(result);

        // Verify that the event no longer exists
        assertTrue(eventRepository.findById(savedEvent.getId()).isEmpty());
    }


    @Test
    void deleteByIdShouldReturnFalseWhenEventDoesNotExist() {

        // Arrange: Use an ID that does not exist
        long nonExistingId = Long.MAX_VALUE;

        // Act: Attempt to delete the event
        boolean result = eventRepository.deleteById(nonExistingId);

        // Assert: Verify deletion was unsuccessful
        assertFalse(result);
    }


    @Test
    void deleteByIdShouldThrowExceptionForInvalidId() {

        // Arrange: Use an invalid ID
        long invalidId = 0;

        // Act and Assert: Verify the expected exception
        assertThrows(
                IllegalArgumentException.class,
                () -> eventRepository.deleteById(invalidId)
        );
    }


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

        for (long participantId : savedParticipantIds) {
            try {
                participantRepository.deleteById(participantId);
            } catch (RuntimeException | Error failure) {
                if (cleanupFailure == null) {
                    cleanupFailure = failure;
                } else {
                    cleanupFailure.addSuppressed(failure);
                }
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
        } catch (SQLException | RuntimeException | Error exception) {
            if (cleanupFailure == null) {
                cleanupFailure = exception;
            } else {
                cleanupFailure.addSuppressed(exception);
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
        String name = "Event Repository Test Organizer";
        String email = "event-repository-" + UUID.randomUUID() + "@test.com";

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
