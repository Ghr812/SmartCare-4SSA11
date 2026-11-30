package tn.esprit.appointment.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Corps de la requete pour creer / modifier un rendez-vous.
 * Exemple JSON :
 * {
 *   "patientId": "11111111-1111-1111-1111-111111111111",
 *   "doctorId":  "22222222-2222-2222-2222-222222222222",
 *   "startAt":   "2026-12-15T10:00:00",
 *   "endAt":     "2026-12-15T10:30:00",
 *   "reason":    "Consultation generale"
 * }
 */
public record AppointmentRequest(
        @NotNull(message = "patientId est obligatoire") UUID patientId,
        @NotNull(message = "doctorId est obligatoire") UUID doctorId,
        @NotNull(message = "startAt est obligatoire") @Future(message = "startAt doit etre dans le futur") LocalDateTime startAt,
        @NotNull(message = "endAt est obligatoire") @Future(message = "endAt doit etre dans le futur") LocalDateTime endAt,
        @Size(max = 255, message = "reason : 255 caracteres maximum") String reason
) {
}
