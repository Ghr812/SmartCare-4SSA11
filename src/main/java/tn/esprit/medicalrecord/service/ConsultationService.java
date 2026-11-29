package tn.esprit.medicalrecord.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.medicalrecord.entity.Consultation;
import tn.esprit.medicalrecord.entity.MedicalRecord;
import tn.esprit.medicalrecord.exception.ResourceNotFoundException;
import tn.esprit.medicalrecord.repository.ConsultationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * CRUD des consultations (toujours rattachees a un dossier medical).
 */
@Service
@Transactional
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final MedicalRecordService medicalRecordService;

    public ConsultationService(ConsultationRepository consultationRepository,
                               MedicalRecordService medicalRecordService) {
        this.consultationRepository = consultationRepository;
        this.medicalRecordService = medicalRecordService;
    }

    // AJOUTER : ajoute une consultation au dossier recordId
    public Consultation addConsultation(UUID recordId, Consultation request) {
        MedicalRecord record = medicalRecordService.getRecord(recordId); // 404 si le dossier n'existe pas

        Consultation consultation = new Consultation();
        consultation.setDate(request.getDate() != null ? request.getDate() : LocalDateTime.now());
        consultation.setDescription(request.getDescription());
        consultation.setPrescription(request.getPrescription());
        record.addConsultation(consultation);

        return consultationRepository.save(consultation);
    }

    // AFFICHER : toutes les consultations
    @Transactional(readOnly = true)
    public List<Consultation> getAllConsultations() {
        return consultationRepository.findAll();
    }

    // AFFICHER : les consultations d'un dossier
    @Transactional(readOnly = true)
    public List<Consultation> getConsultationsByRecord(UUID recordId) {
        medicalRecordService.getRecord(recordId); // 404 si le dossier n'existe pas
        return consultationRepository.findByMedicalRecordId(recordId);
    }

    // AFFICHER : une consultation par son id
    @Transactional(readOnly = true)
    public Consultation getConsultation(UUID id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultation introuvable : " + id));
    }

    // MODIFIER
    public Consultation updateConsultation(UUID id, Consultation request) {
        Consultation consultation = getConsultation(id);
        if (request.getDate() != null) {
            consultation.setDate(request.getDate());
        }
        consultation.setDescription(request.getDescription());
        consultation.setPrescription(request.getPrescription());
        return consultationRepository.save(consultation);
    }

    // SUPPRIMER
    public void deleteConsultation(UUID id) {
        Consultation consultation = getConsultation(id);
        consultation.getMedicalRecord().removeConsultation(consultation); // orphanRemoval supprime la ligne
    }
}
