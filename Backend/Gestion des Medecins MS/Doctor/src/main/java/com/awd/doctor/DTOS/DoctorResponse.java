package com.awd.doctor.DTOS;

import java.math.BigDecimal;
import java.util.UUID;

public record DoctorResponse(
        UUID id,
        UUID userId,
        String licenseNumber,
        BigDecimal consultationFee,
        String specialty
) {
}
