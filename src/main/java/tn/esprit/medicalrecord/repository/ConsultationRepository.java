package tn.esprit.medicalrecord.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.medicalrecord.entity.Consultation;

import java.util.List;
import java.util.UUID;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, UUID> {

    // Toutes les consultations d'un dossier medical (champ medicalRecord.id)
    List<Consultation> findByMedicalRecordId(UUID recordId);
}
