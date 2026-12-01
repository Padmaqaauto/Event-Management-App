
package se.lexicon.eventmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.repository.EventRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EventServiceTest {

    private FakeEventRepository eventRepository;
    private EventService eventService;
    private Organizer organizer;

    @BeforeEach
    void setUp() {

        eventRepository = new FakeEventRepository();

        eventService = new EventService(eventRepository);

        organizer = new Organizer(
                1L,
                "Mather",
                "Mathew.williams@gmail.com",
                LocalDateTime.now(),
                LocalDateTime.now()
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

    // Test 2: Upcoming events should exclude past events.
    @Test
    void getUpcomingEventsShouldReturnOnlyFutureEvents() {

        Event pastEvent = createEvent(
                "Past Workshop",
                LocalDateTime.now().minusDays(2),
                "Malmö"
        );

        Event futureEvent = createEvent(
                "Future Workshop",
                LocalDateTime.now().plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(
                List.of(pastEvent, futureEvent)
        );

        List<Event> result = eventService.getUpcomingEvents();

        assertEquals(1, result.size());
        assertEquals("Future Workshop", result.get(0).getTitle());
    }

    // Test 3: Upcoming events should be sorted chronologically.
    @Test
    void getUpcomingEventsShouldReturnEventsInChronologicalOrder() {

        Event laterEvent = createEvent(
                "Later Workshop",
                LocalDateTime.now().plusDays(5),
                "Malmö"
        );

        Event earlierEvent = createEvent(
                "Earlier Workshop",
                LocalDateTime.now().plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(
                List.of(laterEvent, earlierEvent)
        );

        List<Event> result = eventService.getUpcomingEvents();

        assertEquals(2, result.size());
        assertEquals("Earlier Workshop", result.get(0).getTitle());
        assertEquals("Later Workshop", result.get(1).getTitle());
    }

    // Test 4: All events should be sorted by start date.
    @Test
    void getEventsSortedByStartDateShouldReturnChronologicalOrder() {

        Event thirdEvent = createEvent(
                "Third Workshop",
                LocalDateTime.now().plusDays(10),
                "Malmö"
        );

        Event firstEvent = createEvent(
                "First Workshop",
                LocalDateTime.now().plusDays(2),
                "Malmö"
        );

        Event secondEvent = createEvent(
                "Second Workshop",
                LocalDateTime.now().plusDays(5),
                "Malmö"
        );

        eventRepository.setEvents(
                List.of(thirdEvent, firstEvent, secondEvent)
        );

        List<Event> result = eventService.getEventsSortedByStartDate();

        assertEquals(3, result.size());
        assertEquals("First Workshop", result.get(0).getTitle());
        assertEquals("Second Workshop", result.get(1).getTitle());
        assertEquals("Third Workshop", result.get(2).getTitle());
    }

    // Test 5: Only events from the requested location should be returned.
    @Test
    void getEventsByLocationShouldReturnMatchingEvents() {

        Event malmoEvent = createEvent(
                "Java Workshop",
                LocalDateTime.now().plusDays(2),
                "Malmö"
        );

        Event stockholmEvent = createEvent(
                "Testing Workshop",
                LocalDateTime.now().plusDays(3),
                "Stockholm"
        );

        eventRepository.setEvents(
                List.of(malmoEvent, stockholmEvent)
        );

        List<Event> result = eventService.getEventsByLocation("Malmö");

        assertEquals(1, result.size());
        assertEquals("Java Workshop", result.get(0).getTitle());
    }

    // Test 6: Location filtering should ignore letter casing.
    @Test
    void getEventsByLocationShouldIgnoreCase() {

        Event event = createEvent(
                "Java Workshop",
                LocalDateTime.now().plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(List.of(event));

        List<Event> result = eventService.getEventsByLocation("MALMÖ");

        assertEquals(1, result.size());
        assertEquals("Java Workshop", result.get(0).getTitle());
    }

    // Test 7: Location filtering should trim surrounding spaces.
    @Test
    void getEventsByLocationShouldTrimInput() {

        Event event = createEvent(
                "Java Workshop",
                LocalDateTime.now().plusDays(2),
                "Malmö"
        );

        eventRepository.setEvents(List.of(event));

        List<Event> result =
                eventService.getEventsByLocation("  Malmö  ");

        assertEquals(1, result.size());
        assertEquals("Java Workshop", result.get(0).getTitle());
    }

    // Test 8: Null location should throw an exception.
    @Test
    void getEventsByLocationShouldThrowExceptionWhenLocationIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.getEventsByLocation(null)
        );
    }

    // Test 9: Blank location should throw an exception.
    @Test
    void getEventsByLocationShouldThrowExceptionWhenLocationIsBlank() {

        assertThrows(
                IllegalArgumentException.class,
                () -> eventService.getEventsByLocation("   ")
        );
    }

    // Test 10: Empty repository result should return an empty list.
    @Test
    void getUpcomingEventsShouldReturnEmptyListWhenNoEventsExist() {

        eventRepository.setEvents(List.of());

        List<Event> result = eventService.getUpcomingEvents();

        assertTrue(result.isEmpty());
    }

    // Helper method to create valid Event objects.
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

    // Fake repository used instead of the real JDBC repository.
    private static class FakeEventRepository implements EventRepository {

        private final List<Event> events = new ArrayList<>();

        void setEvents(List<Event> testEvents) {
            events.clear();
            events.addAll(testEvents);
        }

        @Override
        public Event save(Event event) {
            events.add(event);
            return event;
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
        public Event update(Event event) {
            throw new UnsupportedOperationException(
                    "Update is not required in these service tests."
            );
        }

        @Override
        public boolean deleteById(long id) {
            throw new UnsupportedOperationException(
                    "Delete is not required in these service tests."
            );
        }
    }
}
