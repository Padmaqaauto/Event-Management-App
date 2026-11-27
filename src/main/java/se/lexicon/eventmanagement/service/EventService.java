
package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.model.Event;
import se.lexicon.eventmanagement.repository.EventRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EventService {

    private final EventRepository eventRepository;


    // ==========================================
    // Constructor
    // ==========================================

    public EventService(EventRepository eventRepository) {

        if (eventRepository == null) {
            throw new IllegalArgumentException(
                    "Event repository cannot be null."
            );
        }

        this.eventRepository = eventRepository;
    }


    // ==========================================
    // CREATE EVENT
    // ==========================================

    public Event createEvent(Event event) throws SQLException {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event details are required."
            );
        }

        return eventRepository.save(event);
    }


    // ==========================================
    // RETRIEVE ALL EVENTS
    // ==========================================

    public List<Event> getAllEvents() throws SQLException {

        return eventRepository.findAll();
    }


    // ==========================================
    // RETRIEVE EVENT BY ID
    // ==========================================

    public Optional<Event> getEventById(Long id)
            throws SQLException {

        validateId(id);

        return eventRepository.findById(id);
    }


    // ==========================================
    // UPDATE EVENT
    // ==========================================

    public boolean updateEvent(Event event) throws SQLException {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event details are required."
            );
        }

        validateId(event.getId());

        return eventRepository.update(event);
    }


    // ==========================================
    // DELETE EVENT
    // ==========================================

    public boolean deleteEvent(Long id) throws SQLException {

        validateId(id);

        return eventRepository.deleteById(id);
    }


    // ==========================================
    // ID VALIDATION
    // ==========================================

    private void validateId(Long id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }
    }
}
