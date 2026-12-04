package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.repository.OrganizerRepository;

import java.util.List;
import java.util.Optional;

public class OrganizerService {

    private final OrganizerRepository organizerRepository;

    public OrganizerService(OrganizerRepository organizerRepository) {

        if (organizerRepository == null) {
            throw new IllegalArgumentException(
                    "Organizer repository cannot be null."
            );
        }

        this.organizerRepository = organizerRepository;
    }

    public Organizer registerOrganizer(Organizer organizer) {

        if (organizer == null) {
            throw new IllegalArgumentException(
                    "Organizer cannot be null."
            );
        }

        return organizerRepository.save(organizer);
    }

    // Retrieve an organizer by ID
    public Optional<Organizer> getOrganizerById(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Organizer ID must be greater than zero."
            );
        }

        return organizerRepository.findById(id);
    }

    // Retrieve all organizers
    public List<Organizer> getAllOrganizers() {

        return organizerRepository.findAll();
    }
}