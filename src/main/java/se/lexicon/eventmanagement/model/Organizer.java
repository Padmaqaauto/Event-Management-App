package se.lexicon.eventmanagement.model;

import se.lexicon.eventmanagement.validation.EmailAddressValidator;

import java.time.LocalDateTime;

public class Organizer {

    // Organizer details
    private long id;
    private String name;
    private String email;

    // Record Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default Constructor
    public Organizer() {

    }

    //Constructor for creating new organizer
    public Organizer(String name, String email) {
        this.name = normalizeName(name);
        this.email = EmailAddressValidator.normalize(email, "Organizer email");
    }

    // constructor for organizer retrieved from the database
    public Organizer(long id, String name, String email,  LocalDateTime createdAt, LocalDateTime updatedAt) {

        if(id <= 0) {
            throw new IllegalArgumentException("Organizer ID must be greater than zero.");
        }
        this.id = id;

        this.name = normalizeName(name);
        this.email = EmailAddressValidator.normalize(email, "Organizer email");

        if(createdAt == null){
            throw new IllegalArgumentException("Created date cannot be null.");
        }
        this.createdAt = createdAt;

        if(updatedAt == null){
            throw new IllegalArgumentException("Updated date cannot be null.");
        }
        this.updatedAt = updatedAt;

    }

    //Getters
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    //Setters
    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = normalizeName(name);
    }

    public void setEmail(String email) {
        this.email = EmailAddressValidator.normalize(email, "Organizer email");
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Organizer name is required.");
        }
        String normalizedName = name.strip();
        if (normalizedName.length() > 150) {
            throw new IllegalArgumentException(
                    "Organizer name cannot exceed 150 characters."
            );
        }
        return normalizedName;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    @Override
    public String toString() {
        return "Organizer{" +
                "id = " + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';

    }
}
