package com.awd.doctor.Controllers;

import com.awd.doctor.DTOS.AvailabilityCheckResponse;
import com.awd.doctor.DTOS.AvailabilityRequest;
import com.awd.doctor.DTOS.AvailabilityResponse;
import com.awd.doctor.Services.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    // AJOUTER : POST /api/doctors/{doctorId}/availabilities
    @PostMapping("/doctors/{doctorId}/availabilities")
    public ResponseEntity<AvailabilityResponse> addAvailability(@PathVariable UUID doctorId,
                                                                @Valid @RequestBody AvailabilityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(availabilityService.addAvailability(doctorId, request));
    }

    // AFFICHER : GET /api/doctors/{doctorId}/availabilities
    @GetMapping("/doctors/{doctorId}/availabilities")
    public List<AvailabilityResponse> getAvailability(@PathVariable UUID doctorId) {
        return availabilityService.getAvailability(doctorId);
    }

    // VERIFIER : GET /api/doctors/{doctorId}/availabilities/check?dateTime=2026-12-07T09:30
    // (appele par APPOINTMENT-SERVICE avant de creer un rendez-vous)
    @GetMapping("/doctors/{doctorId}/availabilities/check")
    public AvailabilityCheckResponse isAvailable(@PathVariable UUID doctorId,
                                                 @RequestParam
                                                 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                 LocalDateTime dateTime) {
        return availabilityService.isAvailable(doctorId, dateTime);
    }

    // AFFICHER UNE : GET /api/availabilities/{id}
    @GetMapping("/availabilities/{id}")
    public AvailabilityResponse getById(@PathVariable UUID id) {
        return availabilityService.findById(id);
    }

    // MODIFIER : PUT /api/availabilities/{id}
    @PutMapping("/availabilities/{id}")
    public AvailabilityResponse updateAvailability(@PathVariable UUID id,
                                                   @Valid @RequestBody AvailabilityRequest request) {
        return availabilityService.updateAvailability(id, request);
    }

    // SUPPRIMER : DELETE /api/availabilities/{id}
    @DeleteMapping("/availabilities/{id}")
    public ResponseEntity<Void> deleteAvailability(@PathVariable UUID id) {
        availabilityService.deleteAvailability(id);
        return ResponseEntity.noContent().build();
    }
}
