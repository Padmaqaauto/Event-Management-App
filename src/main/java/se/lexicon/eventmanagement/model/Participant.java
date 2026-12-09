package se.lexicon.eventmanagement.model;

import se.lexicon.eventmanagement.validation.EmailAddressValidator;
import se.lexicon.eventmanagement.validation.PhoneNumberNormalizer;

public abstract class Participant {

    private long id;
    private String email;
    private String phoneNumber;

    // constructor for new participant
    public Participant(String email, String phoneNumber) {
        this.email = EmailAddressValidator.normalize(email, "Email");
        this.phoneNumber = normalizePhoneNumber(phoneNumber, true);
    }

    // constructor for existing participant
    public Participant(long id, String email, String phoneNumber) {

        if(id <= 0) {
            throw new IllegalArgumentException(
                    "Participant Id must be greater than zero."
            );
        }

        this.id = id;
        this.email = EmailAddressValidator.normalize(email, "Email");
        this.phoneNumber = normalizePhoneNumber(phoneNumber, false);
    }

    private String normalizePhoneNumber(
            String phoneNumber,
            boolean validateNewNumber
    ) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Phone number cannot be null or blank."
            );
        }
        String normalizedPhoneNumber = phoneNumber.strip();
        if (normalizedPhoneNumber.length() > 40) {
            throw new IllegalArgumentException(
                    "Phone number cannot exceed 40 characters."
            );
        }
        if (validateNewNumber) {
            PhoneNumberNormalizer.normalize(normalizedPhoneNumber);
        }
        return normalizedPhoneNumber;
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
