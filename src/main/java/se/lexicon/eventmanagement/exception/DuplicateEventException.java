package se.lexicon.eventmanagement.exception;

public class DuplicateEventException extends RuntimeException {

    public DuplicateEventException(String message, Throwable cause) {
        super(message, cause);
    }
}
