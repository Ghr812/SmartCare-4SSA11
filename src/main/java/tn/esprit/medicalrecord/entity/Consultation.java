package tn.esprit.medicalrecord.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Consultation rattachee a un dossier medical.
 */
@Entity
@Table(name = "consultation")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Date de la consultation (si vide a la creation -> date du jour)
    private LocalDateTime date;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    private String prescription;

    // Plusieurs consultations -> un seul dossier medical (colonne record_id)
    // @JsonIgnore evite la boucle infinie JSON (dossier -> consultations -> dossier -> ...)
    @ManyToOne
    @JoinColumn(name = "record_id", nullable = false)
    @JsonIgnore
    private MedicalRecord medicalRecord;

    public Consultation() {
    }

    // Expose recordId dans le JSON (comme dans le diagramme : recordId : UUID)
    public UUID getRecordId() {
        return medicalRecord != null ? medicalRecord.getId() : null;
    }

    // Methode du diagramme de classe : resume de la consultation
    public String getDetails() {
        return "Consultation du " + date + " : " + description
                + (prescription != null ? " | Prescription : " + prescription : "");
    }

    // ---------- Getters / Setters ----------

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }

    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }
}
