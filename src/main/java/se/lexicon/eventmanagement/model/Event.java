
package se.lexicon.eventmanagement.model;

import java.time.LocalDateTime;

public class Event {

    // ==========================================
    // Fields
    // ==========================================

    private Long id;
    private String title;
    private String description;
    private LocalDateTime eventDateTime;
    private String location;
    private Integer capacity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    // ==========================================
    // Constructor for Creating a New Event
    // ==========================================

    public Event(
            String title,
            String description,
            LocalDateTime eventDateTime,
            String location,
            Integer capacity) {

        // Validate and assign title
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Event title is required."
            );
        }

        if (title.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Event title must not exceed 150 characters."
            );
        }

        this.title = title.trim();

        // Description is optional
        this.description = description;

        // Validate and assign event date and time
        if (eventDateTime == null) {
            throw new IllegalArgumentException(
                    "Event date and time are required."
            );
        }

        this.eventDateTime = eventDateTime;

        // Validate and assign location
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException(
                    "Event location is required."
            );
        }

        if (location.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Event location must not exceed 150 characters."
            );
        }

        this.location = location.trim();

        // Validate and assign capacity
        if (capacity == null || capacity <= 0) {
            throw new IllegalArgumentException(
                    "Event capacity must be greater than zero."
            );
        }

        this.capacity = capacity;
    }


    // ==========================================
    // Constructor for Existing Database Events
    // ==========================================

    public Event(
            Long id,
            String title,
            String description,
            LocalDateTime eventDateTime,
            String location,
            Integer capacity,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        // Reuse the validation in the new-event constructor
        this(title, description, eventDateTime, location, capacity);

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Event ID must be greater than zero."
            );
        }

        if (createdAt == null) {
            throw new IllegalArgumentException(
                    "Creation timestamp is required."
            );
        }

        if (updatedAt == null) {
            throw new IllegalArgumentException(
                    "Update timestamp is required."
            );
        }

        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    // ==========================================
    // Getters
    // ==========================================

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getEventDateTime() {
        return eventDateTime;
    }

    public String getLocation() {
        return location;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


    // ==========================================
    // toString()
    // ==========================================

    @Override
    public String toString() {

        return "Event {" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", eventDateTime=" + eventDateTime +
                ", location='" + location + '\'' +
                ", capacity=" + capacity +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
