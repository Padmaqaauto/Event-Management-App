
package se.lexicon.eventmanagement.repository;

import se.lexicon.eventmanagement.model.Event;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface EventRepository {

    // Create a new event
    Event save(Event event) throws SQLException;


    // Retrieve all events
    List<Event> findAll() throws SQLException;


    // Retrieve an event using its ID
    Optional<Event> findById(Long id) throws SQLException;


    // Update an existing event
    boolean update(Event event) throws SQLException;


    // Delete an event using its ID
    boolean deleteById(Long id) throws SQLException;
}
