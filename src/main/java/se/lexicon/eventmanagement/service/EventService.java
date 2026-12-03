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
            throw new IllegalArgumentException("eventRepository cannot be null");
        }

        this.eventRepository = eventRepository;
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


    public List<Event> getUpcomingEvents() {

        LocalDateTime currentDateTime =  LocalDateTime.now();

        return eventRepository.findAll()
                .stream()
                .filter(event ->
                        event.getStartDateTime().isAfter(currentDateTime))
                .sorted(Comparator.comparing(Event::getStartDateTime))
                .toList();
    }

    public List<Event> getEventsSortedByStartDate(){

        return eventRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Event::getStartDateTime))
                .toList();
    }

    public List<Event> getEventsByLocation(String location){

        if(location == null || location.isBlank()){
                throw new IllegalArgumentException("location cannot be null or blank");
            }

        return eventRepository.findAll()
                .stream()
                .filter(event ->
                        event.getLocation().equalsIgnoreCase(location.trim()))
                .toList();
    }
}
