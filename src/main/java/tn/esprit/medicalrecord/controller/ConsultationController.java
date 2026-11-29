package tn.esprit.medicalrecord.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.medicalrecord.entity.Consultation;
import tn.esprit.medicalrecord.service.ConsultationService;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints REST des consultations (afficher / modifier / supprimer).
 * L'ajout se fait via POST /api/medical-records/{recordId}/consultations
 * car une consultation appartient toujours a un dossier.
 */
@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    // AFFICHER toutes les consultations : GET /api/consultations
    @GetMapping
    public List<Consultation> getAllConsultations() {
        return consultationService.getAllConsultations();
    }

    // AFFICHER une consultation : GET /api/consultations/{id}
    @GetMapping("/{id}")
    public Consultation getConsultation(@PathVariable UUID id) {
        return consultationService.getConsultation(id);
    }

    // MODIFIER une consultation : PUT /api/consultations/{id}
    @PutMapping("/{id}")
    public Consultation updateConsultation(@PathVariable UUID id,
                                           @Valid @RequestBody Consultation request) {
        return consultationService.updateConsultation(id, request);
    }

    // SUPPRIMER une consultation : DELETE /api/consultations/{id}  -> 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConsultation(@PathVariable UUID id) {
        consultationService.deleteConsultation(id);
        return ResponseEntity.noContent().build();
    }
}
