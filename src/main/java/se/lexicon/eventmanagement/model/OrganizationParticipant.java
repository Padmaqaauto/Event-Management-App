package se.lexicon.eventmanagement.model;

public class OrganizationParticipant extends Participant {

    private String organizationName;
    private String contactPerson;

    /**
     * Constructor for registering a new organization participant.
     */
    public OrganizationParticipant(
            String email,
            String phoneNumber,
            String organizationName,
            String contactPerson) {

        super(email, phoneNumber);

        if (organizationName == null || organizationName.isBlank()) {
            throw new IllegalArgumentException(
                    "Organization name cannot be null or blank."
            );
        }

        if (contactPerson == null || contactPerson.isBlank()) {
            throw new IllegalArgumentException(
                    "Contact person cannot be null or blank."
            );
        }

        this.organizationName = organizationName.trim();
        this.contactPerson = contactPerson.trim();
    }

    /**
     * Constructor for retrieving an existing organization participant.
     */
    public OrganizationParticipant(
            long id,
            String email,
            String phoneNumber,
            String organizationName,
            String contactPerson) {

        super(id, email, phoneNumber);

        if (organizationName == null || organizationName.isBlank()) {
            throw new IllegalArgumentException(
                    "Organization name cannot be null or blank."
            );
        }

        if (contactPerson == null || contactPerson.isBlank()) {
            throw new IllegalArgumentException(
                    "Contact person cannot be null or blank."
            );
        }

        this.organizationName = organizationName.trim();
        this.contactPerson = contactPerson.trim();
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    @Override
    public String getParticipantName() {
        return organizationName + " (Contact: " + contactPerson + ")";
    }
}

