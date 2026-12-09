package se.lexicon.eventmanagement.validation;

import java.util.regex.Pattern;

public final class PhoneNumberNormalizer {

    private static final Pattern FORMATTING_CHARACTERS = Pattern.compile(
            "[\\s()./\\-]",
            Pattern.UNICODE_CHARACTER_CLASS
    );
    private static final Pattern TEN_DIGITS = Pattern.compile("[0-9]{10}");

    private PhoneNumberNormalizer() {
    }

    public static String normalize(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required.");
        }

        String normalizedPhoneNumber = FORMATTING_CHARACTERS
                .matcher(phoneNumber.strip())
                .replaceAll("");

        if (normalizedPhoneNumber.startsWith("+46")) {
            normalizedPhoneNumber = normalizedPhoneNumber.substring(3);
        }

        if (!TEN_DIGITS.matcher(normalizedPhoneNumber).matches()) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits, excluding the default +46 country code."
            );
        }

        return normalizedPhoneNumber;
    }
}
