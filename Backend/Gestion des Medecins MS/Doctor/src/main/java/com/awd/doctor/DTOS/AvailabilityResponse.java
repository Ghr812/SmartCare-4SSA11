package com.awd.doctor.DTOS;

import java.time.LocalTime;
import java.util.UUID;

public record AvailabilityResponse(
        UUID id,
        UUID doctorId,
        String dayOfWeek,
        LocalTime startTime,
        LocalTime endTime
) {
}
