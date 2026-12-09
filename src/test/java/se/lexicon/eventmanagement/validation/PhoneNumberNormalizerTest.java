package se.lexicon.eventmanagement.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhoneNumberNormalizerTest {

    @Test
    void normalizesLocalAndDefaultCountryCodeFormatsToTenDigits() {
        assertEquals(
                "0701234567",
                PhoneNumberNormalizer.normalize("0701234567")
        );
        assertEquals(
                "0701234567",
                PhoneNumberNormalizer.normalize("+46 (070) 123-45-67")
        );
    }

    @Test
    void rejectsNumbersThatDoNotContainTenLocalDigits() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PhoneNumberNormalizer.normalize("070123456")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> PhoneNumberNormalizer.normalize("07012345678")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> PhoneNumberNormalizer.normalize("+1 202 555 0123")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> PhoneNumberNormalizer.normalize("07012345AB")
        );
    }
}
