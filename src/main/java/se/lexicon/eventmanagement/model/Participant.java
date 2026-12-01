package se.lexicon.eventmanagement.model;

public abstract class Participant {

    private long id;
    private String email;
    private String phoneNumber;

    // constructor for new participant
    public Participant(String email, String phoneNumber) {

        if (email == null || email.isBlank()
                || !email.contains("@")
                || !email.contains(".")) {
            throw new IllegalArgumentException(
                    "Email must be valid."
            );
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Phone number cannot be null or blank."
            );
        }
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
    }

    // constructor for existing participant
    public Participant(long id, String email, String phoneNumber) {

        if(id <= 0) {
            throw new IllegalArgumentException(
                    "Participant Id must be greater than zero."
            );
        }

        if (email == null || email.isBlank()
                || !email.contains("@")
                || !email.contains(".")) {
            throw new IllegalArgumentException(
                    "Email must be valid."
            );
        }

        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Phone number cannot be null or blank."
            );
        }

        this.id = id;
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();

    }

    //Getters

    public long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public abstract String getParticipantName();
}
