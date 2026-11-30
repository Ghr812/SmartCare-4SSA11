package tn.esprit.pharmacy.exception;

/** Levée quand l'élément existe déjà -> 409 Conflict */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
