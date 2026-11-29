package tn.esprit.medicalrecord.exception;

/**
 * Levee quand un dossier ou une consultation n'existe pas -> HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
