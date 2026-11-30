package tn.esprit.appointment.exception;

/** -> HTTP 409 (creneau deja pris, changement de statut impossible...) */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
