package tn.esprit.medicalrecord.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Dossier medical d'un patient.
 * Un MedicalRecord contient 0..* Consultations (relation 1 -> 0..*).
 */
@Entity
@Table(name = "medical_record")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Identifiant du patient (gere par le User Service -> on ne garde que son id)
    @Column(nullable = false)
    private UUID patientId;

    @NotBlank(message = "Le diagnostic est obligatoire")
    private String diagnosis;

    private String allergies;

    // Un dossier contient plusieurs consultations.
    // cascade ALL + orphanRemoval : supprimer le dossier supprime aussi ses consultations.
    @OneToMany(mappedBy = "medicalRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Consultation> consultations = new ArrayList<>();

    public MedicalRecord() {
    }

    // Methode utilitaire du diagramme de classe : ajoute une consultation au dossier
    public void addConsultation(Consultation consultation) {
        consultations.add(consultation);
        consultation.setMedicalRecord(this);
    }

    public void removeConsultation(Consultation consultation) {
        consultations.remove(consultation);
        consultation.setMedicalRecord(null);
    }

    // ---------- Getters / Setters ----------

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public List<Consultation> getConsultations() {
        return consultations;
    }

    public void setConsultations(List<Consultation> consultations) {
        this.consultations = consultations;
    }
}
