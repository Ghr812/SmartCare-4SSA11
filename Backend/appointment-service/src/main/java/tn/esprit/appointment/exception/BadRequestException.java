package tn.esprit.appointment.exception;

/** -> HTTP 400 (donnees incoherentes) */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
