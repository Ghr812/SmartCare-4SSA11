package tn.esprit.appointment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.appointment.dto.ReminderRequest;
import tn.esprit.appointment.entity.Reminder;
import tn.esprit.appointment.service.ReminderService;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(name = "Reminders", description = "CRUD des rappels lies aux rendez-vous")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @PostMapping("/api/appointments/{appointmentId}/reminders")
    @Operation(summary = "Ajouter un rappel a un rendez-vous")
    public ResponseEntity<Reminder> create(@PathVariable UUID appointmentId,
                                           @Valid @RequestBody ReminderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reminderService.create(appointmentId, request));
    }

    @GetMapping("/api/appointments/{appointmentId}/reminders")
    @Operation(summary = "Afficher les rappels d'un rendez-vous")
    public List<Reminder> getByAppointment(@PathVariable UUID appointmentId) {
        return reminderService.getByAppointment(appointmentId);
    }

    @GetMapping("/api/reminders")
    @Operation(summary = "Afficher tous les rappels")
    public List<Reminder> getAll() {
        return reminderService.getAll();
    }

    @GetMapping("/api/reminders/{id}")
    @Operation(summary = "Afficher un rappel par id")
    public Reminder getById(@PathVariable UUID id) {
        return reminderService.getById(id);
    }

    @PutMapping("/api/reminders/{id}")
    @Operation(summary = "Modifier un rappel")
    public Reminder update(@PathVariable UUID id, @Valid @RequestBody ReminderRequest request) {
        return reminderService.update(id, request);
    }

    @DeleteMapping("/api/reminders/{id}")
    @Operation(summary = "Supprimer un rappel")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        reminderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
