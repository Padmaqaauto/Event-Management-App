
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
