package se.lexicon.eventmanagement.validation;

import java.util.regex.Pattern;

public final class EmailAddressValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+$",
            Pattern.UNICODE_CHARACTER_CLASS
    );

    private EmailAddressValidator() {
    }

    public static String normalize(String email, String fieldName) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }

        String normalizedEmail = email.strip();
        if (normalizedEmail.length() > 254) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed 254 characters."
            );
        }
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid email address."
            );
        }

        return normalizedEmail;
    }
}
