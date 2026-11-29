package com.awd.doctor.Exceptions;

/** -> 400 Bad Request (regle metier non respectee, ex. heure de fin avant l'heure de debut) */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
