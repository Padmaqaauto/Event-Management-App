package se.lexicon.eventmanagement.model;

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
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        this.name = name;

        if(email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }

        if(!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.email = email;
    }

    // constructor for organizer retrieved from the database
    public Organizer(long id, String name, String email,  LocalDateTime createdAt, LocalDateTime updatedAt) {

        if(id <= 0) {
            throw new IllegalArgumentException("Organizer ID must be greater than zero.");
        }
        this.id = id;

        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        this.name = name;

        if(email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }

        if(!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.email = email;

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
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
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
