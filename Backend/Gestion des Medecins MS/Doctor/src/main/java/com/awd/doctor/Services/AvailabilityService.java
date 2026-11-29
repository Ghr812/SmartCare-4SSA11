package com.awd.doctor.Services;

import com.awd.doctor.DTOS.AvailabilityCheckResponse;
import com.awd.doctor.DTOS.AvailabilityRequest;
import com.awd.doctor.DTOS.AvailabilityResponse;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AvailabilityService {

    AvailabilityResponse addAvailability(UUID doctorId, AvailabilityRequest request);

    List<AvailabilityResponse> getAvailability(UUID doctorId);

    AvailabilityResponse findById(UUID id);

    AvailabilityResponse updateAvailability(UUID id, AvailabilityRequest request);

    void deleteAvailability(UUID id);

    AvailabilityCheckResponse isAvailable(UUID doctorId, LocalDateTime dateTime);
}
