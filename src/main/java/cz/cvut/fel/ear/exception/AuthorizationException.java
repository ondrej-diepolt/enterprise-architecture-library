package cz.cvut.fel.ear.exception;

public class AuthorizationException extends LibraryException {
    public AuthorizationException(String message) {
        super(message);
    }

    public AuthorizationException(String message, Throwable cause) {
        super(message, cause);
    }
}
