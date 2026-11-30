package tn.esprit.appointment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.appointment.entity.ReminderChannel;

import java.time.LocalDateTime;

/**
 * Corps de la requete pour creer / modifier un rappel.
 * Exemple JSON :
 * {
 *   "message":  "Rappel : votre RDV est demain a 10h",
 *   "remindAt": "2026-12-14T10:00:00",
 *   "channel":  "EMAIL",
 *   "sent":     false
 * }
 */
public record ReminderRequest(
        @NotBlank(message = "message est obligatoire") @Size(max = 255) String message,
        @NotNull(message = "remindAt est obligatoire") LocalDateTime remindAt,
        ReminderChannel channel,
        Boolean sent
) {
}
