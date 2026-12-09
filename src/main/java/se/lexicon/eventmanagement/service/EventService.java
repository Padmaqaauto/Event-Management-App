
package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.repository.EventRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class EventService {

    private final EventRepository eventRepository;
    private final Clock clock;

    public EventService(EventRepository eventRepository) {
        this(eventRepository, Clock.systemDefaultZone());
    }

    public EventService(EventRepository eventRepository, Clock clock) {

        if (eventRepository == null) {
            throw new IllegalArgumentException(
                    "eventRepository cannot be null"
            );
        }
        if (clock == null) {
            throw new IllegalArgumentException("clock cannot be null");
        }

        this.eventRepository = eventRepository;
        this.clock = clock;
    }

    // Create a new event
    public Event createEvent(Event event) {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event cannot be null."
            );
        }

        if (event.getDescription() == null || event.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Event description cannot be empty."
            );
        }

        if (!event.getStartDateTime().isAfter(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException(
                    "Event start date and time must be in the future."
            );
        }

        return eventRepository.save(event);
    }

    // Update an existing event
    public Event updateEvent(Event event) {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event cannot be null."
            );
        }

        if (event.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }

        if (event.getDescription() == null || event.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Event description cannot be empty."
            );
        }

        Optional<Event> existingEvent = eventRepository.findById(event.getId());
        if (existingEvent.isPresent()) {
            Event current = existingEvent.get();
            boolean scheduleChanged =
                    !event.getStartDateTime().equals(current.getStartDateTime())
                            || !event.getEndDateTime().equals(current.getEndDateTime());
            if (scheduleChanged
                    && !event.getStartDateTime().isAfter(LocalDateTime.now(clock))) {
                throw new IllegalArgumentException(
                        "A changed event schedule must start in the future."
                );
            }
        }

        return eventRepository.update(event);
    }

    // Delete an event using its ID
    public boolean deleteEvent(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }

        return eventRepository.deleteById(id);
    }

    // Retrieve an event using its ID
    public Optional<Event> getEventById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }

        return eventRepository.findById(id);
    }

    // Retrieve upcoming events in chronological order
    public List<Event> getUpcomingEvents() {

        LocalDateTime currentDateTime = LocalDateTime.now(clock);

        return eventRepository.findAll()
                .stream()
                .filter(event ->
                        event.getStartDateTime().isAfter(currentDateTime))
                .sorted(Comparator.comparing(Event::getStartDateTime))
                .toList();
    }

    // Retrieve all events sorted by start date
    public List<Event> getEventsSortedByStartDate() {

        return eventRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Event::getStartDateTime))
                .toList();
    }

    // Retrieve events by location
    public List<Event> getEventsByLocation(String location) {

        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException(
                    "location cannot be null or blank"
            );
        }

        return eventRepository.findAll()
                .stream()
                .filter(event ->
                        event.getLocation().equalsIgnoreCase(location.trim()))
                .toList();
    }
}
