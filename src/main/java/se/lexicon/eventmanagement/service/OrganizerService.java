package se.lexicon.eventmanagement.service;

import se.lexicon.eventmanagement.exception.DuplicateOrganizerException;
import se.lexicon.eventmanagement.model.Organizer;
import se.lexicon.eventmanagement.repository.OrganizerRepository;
import se.lexicon.eventmanagement.validation.EmailAddressValidator;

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

        validateName(organizer.getName());
        ensureEmailIsAvailable(organizer.getEmail());
        return organizerRepository.save(organizer);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Organizer name is required.");
        }
        if (name.strip().length() > 150) {
            throw new IllegalArgumentException(
                    "Organizer name cannot exceed 150 characters."
            );
        }
    }

    public void ensureEmailIsAvailable(String email) {
        String normalizedEmail = EmailAddressValidator.normalize(
                email,
                "Organizer email"
        );
        if (organizerRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateOrganizerException(
                    "Organizer email already exists.", null
            );
        }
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