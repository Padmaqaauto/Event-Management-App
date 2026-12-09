
package se.lexicon.eventmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.repository.EventRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EventServiceTest {

    private final Clock testClock = Clock.fixed(
            Instant.parse("2026-12-09T10:00:00Z"),
            ZoneOffset.UTC
    );
    private FakeEventRepository eventRepository;
    private EventService eventService;
    private Organizer organizer;

    @BeforeEach
    void setUp() {

        eventRepository = new FakeEventRepository();

        eventService = new EventService(eventRepository, testClock);

        organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(testClock),
                LocalDateTime.now(testClock)
        );
    }

    // Test 1: Constructor should reject a null repository.
    @Test
    void constructorShouldThrowExceptionWhenRepositoryIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new EventService(null)
        );
    }

    @Test
    void constructorShouldThrowExceptionWhenClockIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new EventService(eventRepository, null)
        );
    }

    // Test 2: Create event successfully.
    @Test
    void createEventShouldSaveEvent() {

        Event event = createPersistedEvent(1L, "Java Workshop");

        Event result = eventService.createEvent(event);

        assertNotNull(result);
        assertEquals("Java Workshop", result.getTitle());
        assertTrue(eventRepository.findById(1L).isPresent());
    }

    // Test 3: Creating a null event should throw an exception.
    @Test
    void createEventShouldThrowExceptionWhenEventIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(null)
        );
    }

    @Test
    void createEventShouldRejectPastStartDateTime() {

        Event pastEvent = createEvent(
                "Past Workshop",
                LocalDateTime.now(testClock).minusDays(1),
                "Malmö"
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(pastEvent)
        );

        assertEquals(
                "Event start date and time must be in the future.",
                exception.getMessage()
        );
        assertTrue(eventRepository.findAll().isEmpty());
    }

    @Test
    void createEventShouldRejectBlankDescriptionWithoutSaving() {
        LocalDateTime start = LocalDateTime.now(testClock).plusDays(1);
        LocalDateTime timestamp = LocalDateTime.now(testClock);
        Event event = new Event(
                1L,
                "Workshop",
                " ",
                start,
                start.plusHours(2),
                "Malmö",
                25,
                organizer,
                timestamp,
                timestamp
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );
        assertTrue(eventRepository.findAll().isEmpty());
    }

    @Test
    void createEventShouldRejectStartDateTimeEqualToCurrentTime() {
        Event event = createEvent(
                "Current Workshop",
                LocalDateTime.now(testClock),
                "Malmö"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.createEvent(event)
        );
        assertTrue(eventRepository.findAll().isEmpty());
    }

    @Test
    void createEventShouldAcceptFutureStartDateTime() {
        Event event = createEvent(
                "Future Workshop",
                LocalDateTime.now(testClock).plusMinutes(1),
                "Malmö"
        );

        Event result = eventService.createEvent(event);

        assertNotNull(result);
        assertEquals(1, eventRepository.findAll().size());
    }

    // Test 4: Update event successfully.
    @Test
    void updateEventShouldUpdateExistingEvent() {

        Event originalEvent = createPersistedEvent(1L, "Java Workshop");
        eventRepository.setEvents(List.of(originalEvent));

        Event updatedEvent = createPersistedEvent(1L, "Advanced Java Workshop");

        Event result = eventService.updateEvent(updatedEvent);

        assertEquals("Advanced Java Workshop", result.getTitle());
        assertEquals(
                "Advanced Java Workshop",
                eventRepository.findById(1L).orElseThrow().getTitle()
        );
    }

    @Test
    void updateEventShouldRejectChangedPastScheduleWithoutChangingStoredEvent() {
        Event originalEvent = createPersistedEvent(
                1L,
                "Historical Workshop",
                LocalDateTime.now(testClock).minusDays(2)
        );
        eventRepository.setEvents(List.of(originalEvent));
        Event changedEvent = createPersistedEvent(
                1L,
                "Historical Workshop",
                LocalDateTime.now(testClock).minusDays(1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.updateEvent(changedEvent)
        );
        assertEquals(
                originalEvent.getStartDateTime(),
                eventRepository.findById(1L).orElseThrow().getStartDateTime()
        );
    }

    @Test
    void updateEventShouldAllowUnchangedHistoricalSchedule() {
        Event originalEvent = createPersistedEvent(
                1L,
                "Historical Workshop",
                LocalDateTime.now(testClock).minusDays(2)
        );
        eventRepository.setEvents(List.of(originalEvent));
        Event updatedEvent = new Event(
                1L,
                "Updated Historical Workshop",
                "Event description",
                originalEvent.getStartDateTime(),
                originalEvent.getEndDateTime(),
                originalEvent.getLocation(),
                originalEvent.getCapacity(),
                organizer,
                originalEvent.getCreatedAt(),
                originalEvent.getUpdatedAt()
        );

        Event result = eventService.updateEvent(updatedEvent);

        assertEquals("Updated Historical Workshop", result.getTitle());
        assertEquals(
                originalEvent.getStartDateTime(),
                result.getStartDateTime()
        );
    }

    // Test 5: Updating a null event should throw an exception.
    @Test
    void updateEventShouldThrowExceptionWhenEventIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.updateEvent(null)
        );
    }

    // Test 6: Updating an event with an invalid ID should throw an exception.
    @Test
    void updateEventShouldThrowExceptionWhenEventIdIsInvalid() {

        Event event = createEvent(
                "Java Workshop",
                LocalDateTime.now(testClock).plusDays(2),
                "Malmö"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.updateEvent(event)
        );
    }

    // Test 7: Delete an existing event successfully.
    @Test
    void deleteEventShouldDeleteExistingEvent() {

        Event event = createPersistedEvent(1L, "Java Workshop");
        eventRepository.setEvents(List.of(event));

        boolean result = eventService.deleteEvent(1L);

        assertTrue(result);
        assertTrue(eventRepository.findById(1L).isEmpty());
    }

    // Test 8: Deleting a non-existing event should return false.
    @Test
    void deleteEventShouldReturnFalseWhenEventDoesNotExist() {

        boolean result = eventService.deleteEvent(99L);

        assertFalse(result);
    }

    // Test 9: Deleting with zero ID should throw an exception.
    @Test
    void deleteEventShouldThrowExceptionWhenIdIsZero() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.deleteEvent(0L)
        );
    }

    // Test 10: Deleting with negative ID should throw an exception.
    @Test
    void deleteEventShouldThrowExceptionWhenIdIsNegative() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.deleteEvent(-1L)
        );
    }

    // Test 11: Upcoming events should exclude past events.
    @Test
    void getUpcomingEventsShouldReturnOnlyFutureEvents() {

        Event pastEvent = createEvent(
                "Past Workshop",
                LocalDateTime.now(testClock).minusDays(2),
                "Malmö"
        );

        Event futureEvent = createEvent(
                "Future Workshop",
                LocalDateTime.now(testClock).plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(List.of(pastEvent, futureEvent));

        List<Event> result = eventService.getUpcomingEvents();

        assertEquals(1, result.size());
        assertEquals("Future Workshop", result.get(0).getTitle());
    }

    // Test 12: Upcoming events should be sorted chronologically.
    @Test
    void getUpcomingEventsShouldReturnEventsInChronologicalOrder() {

        Event laterEvent = createEvent(
                "Later Workshop",
                LocalDateTime.now(testClock).plusDays(5),
                "Malmö"
        );

        Event earlierEvent = createEvent(
                "Earlier Workshop",
                LocalDateTime.now(testClock).plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(List.of(laterEvent, earlierEvent));

        List<Event> result = eventService.getUpcomingEvents();

        assertEquals(2, result.size());
        assertEquals("Earlier Workshop", result.get(0).getTitle());
        assertEquals("Later Workshop", result.get(1).getTitle());
    }

    // Test 13: All events should be sorted by start date.
    @Test
    void getEventsSortedByStartDateShouldReturnChronologicalOrder() {

        Event thirdEvent = createEvent(
                "Third Workshop",
                LocalDateTime.now(testClock).plusDays(10),
                "Malmö"
        );

        Event firstEvent = createEvent(
                "First Workshop",
                LocalDateTime.now(testClock).plusDays(2),
                "Malmö"
        );

        Event secondEvent = createEvent(
                "Second Workshop",
                LocalDateTime.now(testClock).plusDays(5),
                "Malmö"
        );

        eventRepository.setEvents(List.of(thirdEvent, firstEvent, secondEvent));

        List<Event> result = eventService.getEventsSortedByStartDate();

        assertEquals(3, result.size());
        assertEquals("First Workshop", result.get(0).getTitle());
        assertEquals("Second Workshop", result.get(1).getTitle());
        assertEquals("Third Workshop", result.get(2).getTitle());
    }

    // Test 14: Only events from the requested location should be returned.
    @Test
    void getEventsByLocationShouldReturnMatchingEvents() {

        Event malmoEvent = createEvent(
                "Java Workshop",
                LocalDateTime.now(testClock).plusDays(2),
                "Malmö"
        );

        Event stockholmEvent = createEvent(
                "Testing Workshop",
                LocalDateTime.now(testClock).plusDays(3),
                "Stockholm"
        );

        eventRepository.setEvents(List.of(malmoEvent, stockholmEvent));

        List<Event> result = eventService.getEventsByLocation("Malmö");

        assertEquals(1, result.size());
        assertEquals("Java Workshop", result.get(0).getTitle());
    }

    // Test 15: Location filtering should ignore letter casing.
    @Test
    void getEventsByLocationShouldIgnoreCase() {

        Event event = createEvent(
                "Java Workshop",
                LocalDateTime.now(testClock).plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(List.of(event));

        List<Event> result = eventService.getEventsByLocation("MALMÖ");

        assertEquals(1, result.size());
        assertEquals("Java Workshop", result.get(0).getTitle());
    }

    // Test 16: Location filtering should trim surrounding spaces.
    @Test
    void getEventsByLocationShouldTrimInput() {

        Event event = createEvent(
                "Java Workshop",
                LocalDateTime.now(testClock).plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(List.of(event));

        List<Event> result = eventService.getEventsByLocation("  Malmö  ");

        assertEquals(1, result.size());
        assertEquals("Java Workshop", result.get(0).getTitle());
    }

    // Test 17: Null location should throw an exception.
    @Test
    void getEventsByLocationShouldThrowExceptionWhenLocationIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.getEventsByLocation(null)
        );
    }

    // Test 18: Blank location should throw an exception.
    @Test
    void getEventsByLocationShouldThrowExceptionWhenLocationIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.getEventsByLocation("   ")
        );
    }

    // Test 19: Empty repository result should return an empty list.
    @Test
    void getUpcomingEventsShouldReturnEmptyListWhenNoEventsExist() {

        eventRepository.setEvents(List.of());

        List<Event> result = eventService.getUpcomingEvents();

        assertTrue(result.isEmpty());
    }

    // Test 20: Existing event should be returned by ID.
    @Test
    void getEventByIdShouldReturnEventWhenIdExists() {

        Event event = createPersistedEvent(1L, "Java Workshop");
        eventRepository.setEvents(List.of(event));

        Optional<Event> result = eventService.getEventById(1L);

        assertTrue(result.isPresent());
        assertEquals("Java Workshop", result.get().getTitle());
    }

    // Test 21: Missing event ID should return an empty Optional.
    @Test
    void getEventByIdShouldReturnEmptyWhenIdDoesNotExist() {

        Optional<Event> result = eventService.getEventById(99L);

        assertTrue(result.isEmpty());
    }

    // Test 22: Zero ID should throw an exception.
    @Test
    void getEventByIdShouldThrowExceptionWhenIdIsZero() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.getEventById(0L)
        );
    }

    // Test 23: Negative ID should throw an exception.
    @Test
    void getEventByIdShouldThrowExceptionWhenIdIsNegative() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.getEventById(-1L)
        );
    }

    // Helper method to create a new Event object.
    private Event createEvent(
            String title,
            LocalDateTime startDateTime,
            String location
    ) {

        LocalDateTime endDateTime = startDateTime.plusHours(2);

        return new Event(
                title,
                "Event description",
                startDateTime,
                endDateTime,
                location,
                25,
                organizer
        );
    }

    // Helper method to create an Event object with a database ID.
    private Event createPersistedEvent(long id, String title) {
        return createPersistedEvent(
                id,
                title,
                LocalDateTime.now(testClock).plusDays(2)
        );
    }

    private Event createPersistedEvent(
            long id,
            String title,
            LocalDateTime startDateTime
    ) {

        LocalDateTime now = LocalDateTime.now(testClock);

        return new Event(
                id,
                title,
                "Event description",
                startDateTime,
                startDateTime.plusHours(2),
                "Malmö",
                25,
                organizer,
                now,
                now
        );
    }

    // Fake repository used instead of the real JDBC repository.
    private static class FakeEventRepository implements EventRepository {

        private final List<Event> events = new ArrayList<>();

        private long nextId = 1L;

        void setEvents(List<Event> testEvents) {
            events.clear();
            events.addAll(testEvents);
        }

        @Override
        public Event save(Event event) {

            Event savedEvent = new Event(
                    nextId++,
                    event.getTitle(),
                    event.getDescription(),
                    event.getStartDateTime(),
                    event.getEndDateTime(),
                    event.getLocation(),
                    event.getCapacity(),
                    event.getOrganizer(),
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );

            events.add(savedEvent);

            return savedEvent;
        }

        @Override
        public Optional<Event> findById(long id) {
            return events.stream()
                    .filter(event -> event.getId() == id)
                    .findFirst();
        }

        @Override
        public List<Event> findAll() {
            return new ArrayList<>(events);
        }

        @Override
        public Event update(Event updatedEvent) {

            for (int i = 0; i < events.size(); i++) {

                if (events.get(i).getId() == updatedEvent.getId()) {
                    events.set(i, updatedEvent);
                    return updatedEvent;
                }
            }

            throw new IllegalArgumentException(
                    "Event with ID " + updatedEvent.getId() + " was not found."
            );
        }

        @Override
        public boolean deleteById(long id) {

            return events.removeIf(event -> event.getId() == id);
        }
    }
}
