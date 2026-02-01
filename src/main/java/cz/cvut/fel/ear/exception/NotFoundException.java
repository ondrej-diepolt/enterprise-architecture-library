package cz.cvut.fel.ear.exception;

public class NotFoundException extends LibraryException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
