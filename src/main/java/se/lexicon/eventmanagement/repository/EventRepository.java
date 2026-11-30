package se.lexicon.eventmanagement.repository;

import se.lexicon.eventmanagement.model.Event;

import java.util.List;
import java.util.Optional;

public interface EventRepository {

    // save a new event in the database
    Event save(Event event);

    // Find an event using its Id
    Optional<Event> findById(long id);

    //Retrieve all events
    List<Event> findAll();

    //Update an existing event
    Event update(Event event);

    //Delete an event by its Id
    boolean deleteById(long id);
}
