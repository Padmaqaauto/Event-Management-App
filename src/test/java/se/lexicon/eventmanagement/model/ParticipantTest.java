
package se.lexicon.eventmanagement.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParticipantTest {

    // Individual participant tests

    @Test
    void shouldCreateIndividualParticipant() {

        IndividualParticipant participant =
                new IndividualParticipant(
                        "john@example.com",
                        "9876543210",
                        "John",
                        "Williams"
                );

        assertEquals("john@example.com", participant.getEmail());
        assertEquals("9876543210", participant.getPhoneNumber());
        assertEquals("John", participant.getFirstName());
        assertEquals("Williams", participant.getLastName());
        assertEquals("John Williams", participant.getParticipantName());
    }

    @Test
    void shouldTrimRegistrationFieldsAndPreservePunctuationAndUnicode() {
        IndividualParticipant participant = new IndividualParticipant(
                "  élodie@example.com  ",
                "  +46 070 123 45 67  ",
                "  O'Connor-Smith  ",
                "  García  "
        );

        assertEquals("élodie@example.com", participant.getEmail());
        assertEquals("+46 070 123 45 67", participant.getPhoneNumber());
        assertEquals("O'Connor-Smith", participant.getFirstName());
        assertEquals("García", participant.getLastName());
    }

    @Test
    void shouldCreateExistingIndividualParticipant() {

        IndividualParticipant participant =
                new IndividualParticipant(
                        1,
                        "john@example.com",
                        "9876543210",
                        "John",
                        "Williams"
                );

        assertEquals(1, participant.getId());
        assertEquals("john@example.com", participant.getEmail());
        assertEquals("John Williams", participant.getParticipantName());
    }

    @Test
    void shouldLoadExistingParticipantWithLegacyPhoneNumber() {
        IndividualParticipant participant = new IndividualParticipant(
                1L,
                "john@example.com",
                "070123456",
                "John",
                "Williams"
        );

        assertEquals("070123456", participant.getPhoneNumber());
    }

    @Test
    void shouldRejectPhoneNumberWithoutTenLocalDigits() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        "john@example.com",
                        "070123456",
                        "John",
                        "Williams"
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenIndividualFirstNameIsBlank() {

        assertThrows(IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        "john@example.com",
                        "9876543210",
                        " ",
                        "Williams"
                ));
    }

    @Test
    void shouldThrowExceptionWhenIndividualLastNameIsBlank() {

        assertThrows(IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        "john@example.com",
                        "9876543210",
                        "John",
                        " "
                ));
    }

    // Organization participant tests

    @Test
    void shouldCreateOrganizationParticipant() {

        OrganizationParticipant participant =
                new OrganizationParticipant(
                        "mary@abc.com",
                        "9876543211",
                        "ABC Technologies",
                        "Mary Smith"
                );

        assertEquals("mary@abc.com", participant.getEmail());
        assertEquals("9876543211", participant.getPhoneNumber());
        assertEquals("ABC Technologies", participant.getOrganizationName());
        assertEquals("Mary Smith", participant.getContactPerson());
        assertEquals(
                "ABC Technologies (Contact: Mary Smith)",
                participant.getParticipantName()
        );
    }

    @Test
    void shouldCreateExistingOrganizationParticipant() {

        OrganizationParticipant participant =
                new OrganizationParticipant(
                        2,
                        "mary@abc.com",
                        "9876543211",
                        "ABC Technologies",
                        "Mary Smith"
                );

        assertEquals(2, participant.getId());
        assertEquals("mary@abc.com", participant.getEmail());
        assertEquals(
                "ABC Technologies (Contact: Mary Smith)",
                participant.getParticipantName()
        );
    }

    @Test
    void shouldThrowExceptionWhenOrganizationNameIsBlank() {

        assertThrows(IllegalArgumentException.class,
                () -> new OrganizationParticipant(
                        "mary@abc.com",
                        "9876543211",
                        " ",
                        "Mary Smith"
                ));
    }

    @Test
    void shouldThrowExceptionWhenContactPersonIsBlank() {

        assertThrows(IllegalArgumentException.class,
                () -> new OrganizationParticipant(
                        "mary@abc.com",
                        "9876543211",
                        "ABC Technologies",
                        " "
                ));
    }

    // Common participant validation tests

    @Test
    void shouldThrowExceptionWhenEmailIsInvalid() {

        assertThrows(IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        "invalid-email",
                        "9876543210",
                        "John",
                        "Williams"
                ));
    }

    @Test
    void shouldThrowExceptionWhenEmailIsNull() {

        assertThrows(IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        null,
                        "9876543210",
                        "John",
                        "Williams"
                ));
    }

    @Test
    void shouldThrowExceptionWhenPhoneNumberIsBlank() {

        assertThrows(IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        "john@example.com",
                        " ",
                        "John",
                        "Williams"
                ));
    }

    @Test
    void shouldThrowExceptionWhenPhoneNumberIsNull() {

        assertThrows(IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        "john@example.com",
                        null,
                        "John",
                        "Williams"
                ));
    }

    @Test
    void shouldRejectParticipantFieldsLongerThanDatabaseColumns() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new IndividualParticipant(
                                "a".repeat(250) + "@example.com",
                                "123",
                                "First",
                                "Last"
                        )
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new IndividualParticipant(
                                "person@example.com",
                                "1".repeat(41),
                                "First",
                                "Last"
                        )
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new IndividualParticipant(
                                "person@example.com",
                                "123",
                                "N".repeat(101),
                                "Last"
                        )
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new OrganizationParticipant(
                                "person@example.com",
                                "123",
                                "N".repeat(151),
                                "Contact"
                        )
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenParticipantIdIsZero() {

        assertThrows(IllegalArgumentException.class,
                () -> new IndividualParticipant(
                        0,
                        "john@example.com",
                        "9876543210",
                        "John",
                        "Williams"
                ));
    }

    @Test
    void shouldThrowExceptionWhenParticipantIdIsNegative() {

        assertThrows(IllegalArgumentException.class,
                () -> new OrganizationParticipant(
                        -1,
                        "mary@abc.com",
                        "9876543211",
                        "ABC Technologies",
                        "Mary Smith"
                ));
    }

    // Polymorphism test

    @Test
    void shouldSupportPolymorphismForDifferentParticipantTypes() {

        Participant individual =
                new IndividualParticipant(
                        "john@example.com",
                        "9876543210",
                        "John",
                        "Williams"
                );

        Participant organization =
                new OrganizationParticipant(
                        "mary@abc.com",
                        "9876543211",
                        "ABC Technologies",
                        "Mary Smith"
                );

        assertEquals("John Williams", individual.getParticipantName());

        assertEquals(
                "ABC Technologies (Contact: Mary Smith)",
                organization.getParticipantName()
        );
    }
}
