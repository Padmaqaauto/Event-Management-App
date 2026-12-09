package se.lexicon.eventmanagement.model;

public class IndividualParticipant extends Participant {

    private String firstName;
    private String lastName;

    //constructor for new participant
    public IndividualParticipant(String email, String phoneNumber, String firstName, String lastName) {
        super(email, phoneNumber);

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException(
                    "First name cannot be null or blank."
            );
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException(
                    "Last name cannot be null or blank."
            );
        }

        this.firstName = normalizeRequiredText(firstName, "First name");
        this.lastName = normalizeRequiredText(lastName, "Last name");
    }

    //constructor for existing participant
    public IndividualParticipant(
            long id,
            String email,
            String phoneNumber,
            String firstName,
            String lastName) {

        super(id, email, phoneNumber);

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException(
                    "First name cannot be null or blank."
            );
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException(
                    "Last name cannot be null or blank."
            );
        }

        this.firstName = normalizeRequiredText(firstName, "First name");
        this.lastName = normalizeRequiredText(lastName, "Last name");
    }

    private String normalizeRequiredText(String value, String fieldName) {
        String normalizedValue = value.strip();
        if (normalizedValue.length() > 100) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed 100 characters."
            );
        }
        return normalizedValue;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    @Override
    public String getParticipantName() {
        return firstName + " " + lastName;
    }
}
