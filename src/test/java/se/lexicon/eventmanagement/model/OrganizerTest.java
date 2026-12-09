package se.lexicon.eventmanagement.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrganizerTest {

    @Test
    void shouldTrimNameAndEmailWhenConstructed() {
        Organizer organizer = new Organizer(
                "  Community Center  ",
                "  organizer@example.com  "
        );

        assertEquals("Community Center", organizer.getName());
        assertEquals("organizer@example.com", organizer.getEmail());
    }

    @Test
    void shouldRejectInvalidAndOverlongRegistrationFields() {
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Organizer(" ", "valid@example.com")
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Organizer("Organizer", "not-an-email")
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Organizer(
                                "N".repeat(151),
                                "valid@example.com"
                        )
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> new Organizer(
                                "Organizer",
                                "a".repeat(245) + "@example.com"
                        )
                )
        );
    }

    @Test
    void settersApplyTheSameNameAndEmailValidation() {
        Organizer organizer = new Organizer(
                "Organizer",
                "organizer@example.com"
        );

        organizer.setName("  Updated Center  ");
        organizer.setEmail("  updated@example.com  ");

        assertEquals("Updated Center", organizer.getName());
        assertEquals("updated@example.com", organizer.getEmail());
        assertThrows(
                IllegalArgumentException.class,
                () -> organizer.setName(" ")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> organizer.setEmail("invalid")
        );
    }
}
