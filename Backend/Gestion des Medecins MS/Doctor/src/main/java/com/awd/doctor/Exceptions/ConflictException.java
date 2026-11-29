package com.awd.doctor.Exceptions;

/** -> 409 Conflict (doublon, chevauchement de creneaux...) */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
