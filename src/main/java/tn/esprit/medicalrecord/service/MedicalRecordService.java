package tn.esprit.medicalrecord.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.medicalrecord.entity.MedicalRecord;
import tn.esprit.medicalrecord.exception.ResourceNotFoundException;
import tn.esprit.medicalrecord.repository.MedicalRecordRepository;

import java.util.List;
import java.util.UUID;

/**
 * CRUD des dossiers medicaux.
 */
@Service
@Transactional
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;

    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
    }

    // AJOUTER : cree un dossier pour un patient
    public MedicalRecord createRecord(UUID patientId, MedicalRecord request) {
        MedicalRecord record = new MedicalRecord();
        record.setPatientId(patientId);
        record.setDiagnosis(request.getDiagnosis());
        record.setAllergies(request.getAllergies());
        return medicalRecordRepository.save(record);
    }

    // AFFICHER : tous les dossiers
    @Transactional(readOnly = true)
    public List<MedicalRecord> getAllRecords() {
        return medicalRecordRepository.findAll();
    }

    // AFFICHER : un dossier par son id
    @Transactional(readOnly = true)
    public MedicalRecord getRecord(UUID id) {
        return medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier medical introuvable : " + id));
    }

    // AFFICHER : les dossiers d'un patient
    @Transactional(readOnly = true)
    public List<MedicalRecord> findByPatient(UUID patientId) {
        return medicalRecordRepository.findByPatientId(patientId);
    }

    // MODIFIER : met a jour diagnostic et allergies
    public MedicalRecord updateRecord(UUID id, MedicalRecord request) {
        MedicalRecord record = getRecord(id);
        record.setDiagnosis(request.getDiagnosis());
        record.setAllergies(request.getAllergies());
        return medicalRecordRepository.save(record);
    }

    // SUPPRIMER : supprime le dossier (et ses consultations grace au cascade)
    public void deleteRecord(UUID id) {
        MedicalRecord record = getRecord(id);
        medicalRecordRepository.delete(record);
    }
}
