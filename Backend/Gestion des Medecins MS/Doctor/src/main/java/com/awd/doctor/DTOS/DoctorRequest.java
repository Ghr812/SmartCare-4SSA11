package com.awd.doctor.DTOS;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/** Corps JSON pour creer ou modifier un medecin. */
public record DoctorRequest(
        @NotNull(message = "userId is required")
        UUID userId,

        @NotBlank(message = "licenseNumber is required")
        @Size(max = 50, message = "licenseNumber must not exceed 50 characters")
        String licenseNumber,

        @NotNull(message = "consultationFee is required")
        @DecimalMin(value = "0.0", message = "consultationFee must be positive")
        BigDecimal consultationFee,

        @NotBlank(message = "specialty is required")
        @Size(max = 100, message = "specialty must not exceed 100 characters")
        String specialty
) {
}
