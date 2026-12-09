package se.lexicon.eventmanagement.model;

import java.time.LocalDateTime;

public class Event {

    //fields
    private long id;
    private String title;
    private String description;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String location;
    private int capacity;
    private Organizer organizer;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor for creating new event
    public Event(String title, String description, LocalDateTime startDateTime, LocalDateTime endDateTime, String location, int capacity, Organizer organizer) {
        // Validate title
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event title cannot be empty.");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Event description cannot be empty."
            );
        }

        // Validate start date and time
        if (startDateTime == null) {
            throw new IllegalArgumentException("Event start date and time cannot be null.");
        }

        // Validate end date and time
        if (endDateTime == null) {
            throw new IllegalArgumentException("Event end date and time cannot be null.");
        }
        if(!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException("Event end date and time must be after the start date and time.");
        }

        // Validate Location
        if(location == null || location.isBlank()) {
            throw new IllegalArgumentException("Event location cannot be empty.");
        }

        // validate capacity
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Event capacity must be greater than zero."
            );
        }

        //validate organizer
        if(organizer == null || organizer.getId() <= 0 ) {
            throw new IllegalArgumentException("A valid organizer is required for the event.");
        }

        // Assign values after validation
        this.title = title.trim();
        this.description = description;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.location = location.trim();
        this.capacity = capacity;
        this.organizer = organizer;
    }

    // Constructor for an event retrieved from the database
    public Event(long id, String title, String description,
                 LocalDateTime startDateTime, LocalDateTime endDateTime,
                 String location, int capacity, Organizer organizer,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {

        // Validate ID
        if (id <= 0) {
            throw new IllegalArgumentException("Event ID must be greater than zero.");
        }

        // Validate title
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event title cannot be empty.");
        }

        // Validate start date and time
        if (startDateTime == null) {
            throw new IllegalArgumentException("Event start date and time cannot be null.");
        }

        // Validate end date and time
        if (endDateTime == null) {
            throw new IllegalArgumentException("Event end date and time cannot be null.");
        }

        if (!endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException("Event end date and time must be after the start date and time.");
        }

        // Validate location
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Event location cannot be empty.");
        }

        // Validate capacity
        if (capacity <= 0) {
            throw new IllegalArgumentException("Event capacity must be greater than zero.");
        }

        // Validate organizer
        if (organizer == null || organizer.getId() <= 0) {
            throw new IllegalArgumentException("A valid organizer is required for the event.");
        }

        // Validate timestamps
        if (createdAt == null) {
            throw new IllegalArgumentException("Event creation date cannot be null.");
        }

        if (updatedAt == null) {
            throw new IllegalArgumentException("Event update date cannot be null.");
        }

        // Assign values after validation
        this.id = id;
        this.title = title.trim();
        this.description = description;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.location = location.trim();
        this.capacity = capacity;
        this.organizer = organizer;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    //Getters
    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    public Organizer getOrganizer() {
        return organizer;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", startDateTime=" + startDateTime +
                ", endDateTime=" + endDateTime +
                ", location='" + location + '\'' +
                ", capacity=" + capacity +
                ", organizer=" + organizer +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}


