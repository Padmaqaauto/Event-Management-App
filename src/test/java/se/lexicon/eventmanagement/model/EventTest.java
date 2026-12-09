package se.lexicon.eventmanagement.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class EventTest {

    @Test
    void shouldRejectBlankDescriptionForNewEvent() {
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        LocalDateTime start = LocalDateTime.now().plusDays(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Event(
                        "Java Workshop",
                        "   ",
                        start,
                        start.plusHours(2),
                        "Malmö",
                        25,
                        organizer
                )
        );
    }

    @Test
    void shouldAllowHistoricalDatesWhenLoadingPersistedEvent() {
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        LocalDateTime start = LocalDateTime.now().minusDays(2);
        LocalDateTime timestamp = LocalDateTime.now();

        Event event = new Event(
                1L,
                "Historical Workshop",
                "Historical event",
                start,
                start.plusHours(2),
                "Malmö",
                25,
                organizer,
                timestamp,
                timestamp
        );

        assertEquals(start, event.getStartDateTime());
    }

    @Test
    void shouldCreateEventWhenValidDetailsAreProvided() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act
        Event event = new Event(
                "Java Workshop",
                "Java programming workshop",
                startDateTime,
                endDateTime,
                "Malmö",
                25,
                organizer
        );

        // Assert
        assertNotNull(event);
        assertEquals("Java Workshop", event.getTitle());
        assertEquals("Java programming workshop", event.getDescription());
        assertEquals(startDateTime, event.getStartDateTime());
        assertEquals(endDateTime, event.getEndDateTime());
        assertEquals("Malmö", event.getLocation());
        assertEquals(25, event.getCapacity());
        assertEquals(organizer, event.getOrganizer());
    }


    @Test
    void shouldThrowExceptionWhenCapacityIsZero() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        0,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenTitleIsBlank() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "   ",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenTitleIsNull() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        null,
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenStartDateTimeIsNull() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        null,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenEndDateTimeIsNull() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        null,
                        "Malmö",
                        25,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenEndDateTimeIsBeforeStartDateTime() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenStartAndEndDateTimeAreEqual() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenLocationIsBlank() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "   ",
                        25,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenLocationIsNull() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        null,
                        25,
                        organizer
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenOrganizerIsNull() {

        // Arrange
        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        null
                )
        );
    }


    @Test
    void shouldCreateRetrievedEventWhenValidDetailsAreProvided() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 11, 30, 10, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 11, 30, 11, 0);

        // Act
        Event event = new Event(
                1L,
                "Java Workshop",
                "Java programming workshop",
                startDateTime,
                endDateTime,
                "Malmö",
                25,
                organizer,
                createdAt,
                updatedAt
        );

        // Assert
        assertNotNull(event);
        assertEquals(1L, event.getId());
        assertEquals("Java Workshop", event.getTitle());
        assertEquals("Java programming workshop", event.getDescription());
        assertEquals(startDateTime, event.getStartDateTime());
        assertEquals(endDateTime, event.getEndDateTime());
        assertEquals("Malmö", event.getLocation());
        assertEquals(25, event.getCapacity());
        assertEquals(organizer, event.getOrganizer());
        assertEquals(createdAt, event.getCreatedAt());
        assertEquals(updatedAt, event.getUpdatedAt());
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventIdIsZero() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 11, 30, 10, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 11, 30, 11, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        0L,
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer,
                        createdAt,
                        updatedAt
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenCreatedAtIsNull() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 11, 30, 11, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L,
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer,
                        null,
                        updatedAt
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenUpdatedAtIsNull() {

        // Arrange
        Organizer organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        LocalDateTime startDateTime =
                LocalDateTime.of(2027, 6, 10, 10, 0);

        LocalDateTime endDateTime =
                LocalDateTime.of(2027, 6, 10, 12, 0);

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 11, 30, 10, 0);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L,
                        "Java Workshop",
                        "Java programming workshop",
                        startDateTime,
                        endDateTime,
                        "Malmö",
                        25,
                        organizer,
                        createdAt,
                        null
                )
        );
    }


    @Test
    void shouldThrowExceptionWhenCapacityIsNegative() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        "Java Workshop", "Java programming workshop",
                        start, end, "Malmö", -5, organizer
                )
        );
    }

    @Test
    void shouldTrimTitleAndLocationWhenCreatingNewEvent() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);

        Event event = new Event(
                "  Java Workshop  ",
                "Java programming workshop",
                start, end, "  Malmö  ", 25, organizer
        );

        assertEquals("Java Workshop", event.getTitle());
        assertEquals("Malmö", event.getLocation());
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventTitleIsNull() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, null, "Description",
                        start, end, "Malmö", 25,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventTitleIsBlank() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "   ", "Description",
                        start, end, "Malmö", 25,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventStartDateTimeIsNull() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "Java Workshop", "Description",
                        null, end, "Malmö", 25,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventEndDateTimeIsNull() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "Java Workshop", "Description",
                        start, null, "Malmö", 25,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventEndIsBeforeStart() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "Java Workshop", "Description",
                        start, end, "Malmö", 25,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventLocationIsBlank() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "Java Workshop", "Description",
                        start, end, "   ", 25,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventLocationIsNull() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "Java Workshop", "Description",
                        start, end, null, 25,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventCapacityIsZero() {

        Organizer organizer = new Organizer(
                1L, "Mather", "Mathew.williams@gmail.com",
                LocalDateTime.now(), LocalDateTime.now()
        );

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "Java Workshop", "Description",
                        start, end, "Malmö", 0,
                        organizer, timestamp, timestamp
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenRetrievedEventOrganizerIsNull() {

        LocalDateTime start = LocalDateTime.of(2027, 6, 10, 10, 0);
        LocalDateTime end = LocalDateTime.of(2027, 6, 10, 12, 0);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(IllegalArgumentException.class, () ->
                new Event(
                        1L, "Java Workshop", "Description",
                        start, end, "Malmö", 25,
                        null, timestamp, timestamp
                )
        );
    }


}
