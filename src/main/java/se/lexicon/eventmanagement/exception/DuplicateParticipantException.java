package se.lexicon.eventmanagement.exception;

public class DuplicateParticipantException extends RuntimeException {

    public DuplicateParticipantException(String message, Throwable cause) {
        super(message, cause);
    }
}
