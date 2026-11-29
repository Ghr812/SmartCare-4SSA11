package tn.esprit.medicalrecord.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.medicalrecord.entity.Consultation;
import tn.esprit.medicalrecord.entity.MedicalRecord;
import tn.esprit.medicalrecord.service.ConsultationService;
import tn.esprit.medicalrecord.service.MedicalRecordService;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints REST des dossiers medicaux (contrat d'API SmartCare, port 8085).
 */
@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final ConsultationService consultationService;

    public MedicalRecordController(MedicalRecordService medicalRecordService,
                                   ConsultationService consultationService) {
        this.medicalRecordService = medicalRecordService;
        this.consultationService = consultationService;
    }

    // AJOUTER un dossier : POST /api/medical-records/patients/{patientId}  -> 201
    @PostMapping("/patients/{patientId}")
    public ResponseEntity<MedicalRecord> createRecord(@PathVariable UUID patientId,
                                                      @Valid @RequestBody MedicalRecord request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(medicalRecordService.createRecord(patientId, request));
    }

    // AFFICHER tous les dossiers : GET /api/medical-records  -> 200
    @GetMapping
    public List<MedicalRecord> getAllRecords() {
        return medicalRecordService.getAllRecords();
    }

    // AFFICHER un dossier : GET /api/medical-records/{id}  -> 200 / 404
    @GetMapping("/{id}")
    public MedicalRecord getRecord(@PathVariable UUID id) {
        return medicalRecordService.getRecord(id);
    }

    // AFFICHER les dossiers d'un patient : GET /api/medical-records/patients/{patientId}  -> 200
    @GetMapping("/patients/{patientId}")
    public List<MedicalRecord> findByPatient(@PathVariable UUID patientId) {
        return medicalRecordService.findByPatient(patientId);
    }

    // MODIFIER un dossier : PUT /api/medical-records/{id}  -> 200 / 404
    @PutMapping("/{id}")
    public MedicalRecord updateRecord(@PathVariable UUID id,
                                      @Valid @RequestBody MedicalRecord request) {
        return medicalRecordService.updateRecord(id, request);
    }

    // SUPPRIMER un dossier : DELETE /api/medical-records/{id}  -> 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable UUID id) {
        medicalRecordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }

    // ---------- Consultations d'un dossier ----------

    // AJOUTER une consultation : POST /api/medical-records/{recordId}/consultations  -> 201
    @PostMapping("/{recordId}/consultations")
    public ResponseEntity<Consultation> addConsultation(@PathVariable UUID recordId,
                                                        @Valid @RequestBody Consultation request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(consultationService.addConsultation(recordId, request));
    }

    // AFFICHER les consultations d'un dossier : GET /api/medical-records/{recordId}/consultations
    @GetMapping("/{recordId}/consultations")
    public List<Consultation> getConsultationsByRecord(@PathVariable UUID recordId) {
        return consultationService.getConsultationsByRecord(recordId);
    }
}
