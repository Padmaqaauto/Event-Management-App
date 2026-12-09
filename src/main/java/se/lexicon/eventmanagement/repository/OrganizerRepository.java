package se.lexicon.eventmanagement.repository;

import se.lexicon.eventmanagement.model.Organizer;

import java.util.List;
import java.util.Optional;

public interface OrganizerRepository {

    // Save a new organizer
    Organizer save(Organizer organizer);

    // Find an organizer using its ID
    Optional<Organizer> findById(long id);

    // Check whether an email address is already registered
    boolean existsByEmail(String email);

    // Retrieve all organizers
    List<Organizer> findAll();
}