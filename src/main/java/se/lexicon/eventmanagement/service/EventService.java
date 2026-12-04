
package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.repository.EventRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {

        if (eventRepository == null) {
            throw new IllegalArgumentException(
                    "eventRepository cannot be null"
            );
        }

        this.eventRepository = eventRepository;
    }

    // Create a new event
    public Event createEvent(Event event) {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event cannot be null."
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

        LocalDateTime currentDateTime = LocalDateTime.now();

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
