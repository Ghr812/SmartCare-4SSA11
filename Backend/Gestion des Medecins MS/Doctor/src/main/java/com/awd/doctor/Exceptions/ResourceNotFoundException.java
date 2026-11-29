package com.awd.doctor.Exceptions;

import java.util.UUID;

/** -> 404 Not Found */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, UUID id) {
        super(resource + " with id " + id + " not found");
    }
}
