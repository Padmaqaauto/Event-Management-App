package se.lexicon.eventmanagement.repository;

import se.lexicon.eventmanagement.model.Organizer;

import java.util.List;
import java.util.Optional;

public interface OrganizerRepository {

    // Find an organizer using its ID
    Optional<Organizer> findById(long id);

    // Retrieve all organizers
    List<Organizer> findAll();
}