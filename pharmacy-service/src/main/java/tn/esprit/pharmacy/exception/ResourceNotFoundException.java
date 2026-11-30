package tn.esprit.pharmacy.exception;

/** Levée quand l'élément demandé n'existe pas -> 404 Not Found */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
