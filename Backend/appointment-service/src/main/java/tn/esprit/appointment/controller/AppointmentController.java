package tn.esprit.appointment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.appointment.dto.AppointmentRequest;
import tn.esprit.appointment.entity.Appointment;
import tn.esprit.appointment.service.AppointmentService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointments", description = "CRUD des rendez-vous + confirmation / annulation")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @Operation(summary = "Ajouter un rendez-vous (statut initial : PENDING)")
    public ResponseEntity<Appointment> create(@Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.create(request));
    }

    @GetMapping
    @Operation(summary = "Afficher tous les rendez-vous")
    public List<Appointment> getAll() {
        return appointmentService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher un rendez-vous par id")
    public Appointment getById(@PathVariable UUID id) {
        return appointmentService.getById(id);
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Afficher les rendez-vous d'un patient")
    public List<Appointment> getByPatient(@PathVariable UUID patientId) {
        return appointmentService.getByPatient(patientId);
    }

    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Afficher les rendez-vous d'un medecin")
    public List<Appointment> getByDoctor(@PathVariable UUID doctorId) {
        return appointmentService.getByDoctor(doctorId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un rendez-vous")
    public Appointment update(@PathVariable UUID id, @Valid @RequestBody AppointmentRequest request) {
        return appointmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un rendez-vous (et ses rappels)")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Confirmer un rendez-vous (PENDING -> CONFIRMED)")
    public Appointment confirm(@PathVariable UUID id) {
        return appointmentService.confirm(id);
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Annuler un rendez-vous (-> CANCELLED)")
    public Appointment cancel(@PathVariable UUID id) {
        return appointmentService.cancel(id);
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Terminer un rendez-vous (CONFIRMED -> COMPLETED)")
    public Appointment complete(@PathVariable UUID id) {
        return appointmentService.complete(id);
    }
}
