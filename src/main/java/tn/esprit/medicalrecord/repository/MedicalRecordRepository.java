package tn.esprit.medicalrecord.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.medicalrecord.entity.MedicalRecord;

import java.util.List;
import java.util.UUID;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, UUID> {

    // findById, findAll, save, deleteById ... sont fournis par JpaRepository

    // Tous les dossiers d'un patient
    List<MedicalRecord> findByPatientId(UUID patientId);
}
