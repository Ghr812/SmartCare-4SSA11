package com.awd.doctor.DTOS;

import java.time.LocalDateTime;
import java.util.UUID;

/** Reponse de la verification de disponibilite (utilisee par APPOINTMENT-SERVICE). */
public record AvailabilityCheckResponse(
        UUID doctorId,
        LocalDateTime dateTime,
        boolean available
) {
}
