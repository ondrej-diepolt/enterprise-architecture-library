package cz.cvut.fel.ear.exception;

public class BadRequestException extends LibraryException {
    public BadRequestException(String message) {
        super(message);
    }
    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
