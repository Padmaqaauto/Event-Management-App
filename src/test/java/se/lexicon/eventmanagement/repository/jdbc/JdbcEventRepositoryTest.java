
package se.lexicon.eventmanagement.repository.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.database.DatabaseConfig;
import se.lexicon.eventmanagement.database.DatabaseConnection;
import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.Organizer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class JdbcEventRepositoryTest {

    private DatabaseConnection databaseConnection;
    private JdbcEventRepository eventRepository;
    private Event savedEvent;

    @BeforeEach
    void setUp() {
        DatabaseConfig databaseConfig;
        try {
            databaseConfig = new DatabaseConfig();
        } catch (IllegalStateException exception) {
            if ("Set DB_PASSWORD or configure db.password".equals(exception.getMessage())) {
                Assumptions.abort("Skipping JDBC integration test: database password is not configured");
            }
            throw exception;
        }

        databaseConnection = new DatabaseConnection(databaseConfig);

        eventRepository = new JdbcEventRepository(databaseConnection);
    }

    @Test
    void saveShouldInsertEventAndReturnGeneratedValues() {

        // Arrange: Create an organizer with an existing database ID
        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                now,
                now
        );

        // Arrange: Create a new event
        Event event = new Event(
                "JUnit Integration Test Event",
                "Testing JDBC event insertion",
                LocalDateTime.of(2027, 1, 15, 10, 0),
                LocalDateTime.of(2027, 1, 15, 12, 0),
                "Malmo",
                20,
                organizer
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

        // Arrange: Create an existing organizer
        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                now,
                now
        );

        // Arrange: Create and save an event
        Event event = new Event(
                "Find Event Test",
                "Testing event retrieval by ID",
                LocalDateTime.of(2027, 2, 10, 10, 0),
                LocalDateTime.of(2027, 2, 10, 12, 0),
                "Malmo",
                25,
                organizer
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
        assertEquals("Mather", foundEvent.get().getOrganizer().getName());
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

        // Arrange: Create an organizer
        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                now,
                now
        );

        // Arrange: Create and save a test event
        Event event = new Event(
                "Find All Test Event",
                "Testing retrieval of all events",
                LocalDateTime.of(2027, 3, 10, 10, 0),
                LocalDateTime.of(2027, 3, 10, 12, 0),
                "Malmo",
                30,
                organizer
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
        assertEquals("Mather", foundEvent.getOrganizer().getName());
    }


    @Test
    void updateShouldModifyExistingEvent() {

        // Arrange: Create an organizer
        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                now,
                now
        );

        // Arrange: Create and save the original event
        Event originalEvent = new Event(
                "Original Event Title",
                "Original description",
                LocalDateTime.of(2027, 4, 10, 10, 0),
                LocalDateTime.of(2027, 4, 10, 12, 0),
                "Malmo",
                20,
                organizer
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
                organizer,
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
    void updateShouldThrowExceptionWhenEventDoesNotExist() {

        // Arrange: Create an organizer
        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                now,
                now
        );

        // Arrange: Create an event with an ID that does not exist
        Event nonExistingEvent = new Event(
                Long.MAX_VALUE,
                "Non-existing Event",
                "Testing update for a missing event",
                LocalDateTime.of(2027, 5, 10, 10, 0),
                LocalDateTime.of(2027, 5, 10, 12, 0),
                "Malmo",
                20,
                organizer,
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

        // Arrange: Create an organizer
        LocalDateTime now = LocalDateTime.now();

        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                now,
                now
        );

        // Arrange: Create and save an event
        Event event = new Event(
                "Delete Test Event",
                "Testing event deletion",
                LocalDateTime.of(2027, 6, 10, 10, 0),
                LocalDateTime.of(2027, 6, 10, 12, 0),
                "Malmo",
                20,
                organizer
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

        // Delete the test event so repeated test runs do not
        // leave additional test records in the database.
        if (savedEvent != null) {

            String sql = "DELETE FROM public.event WHERE id = ?";

            try (Connection connection = databaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, savedEvent.getId());

                statement.executeUpdate();
            }
        }
    }
}
