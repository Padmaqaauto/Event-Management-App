package se.lexicon.eventmanagement.exception;

public class DuplicateInvitationException extends RuntimeException {

    public DuplicateInvitationException(String message) {
        super(message);
    }

    public DuplicateInvitationException(String message, Throwable cause) {
        super(message, cause);
    }
}