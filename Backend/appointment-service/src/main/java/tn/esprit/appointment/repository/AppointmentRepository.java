package tn.esprit.appointment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.appointment.entity.Appointment;
import tn.esprit.appointment.entity.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientId(UUID patientId);

    List<Appointment> findByDoctorId(UUID doctorId);

    /**
     * Chevauchement de creneau pour un medecin :
     * un RDV (non annule) tel que startAt < nouveauEnd ET endAt > nouveauStart.
     */
    boolean existsByDoctorIdAndStatusNotAndStartAtLessThanAndEndAtGreaterThan(
            UUID doctorId, AppointmentStatus excludedStatus, LocalDateTime endAt, LocalDateTime startAt);

    /** Meme verification, en ignorant le RDV en cours de modification. */
    boolean existsByDoctorIdAndStatusNotAndStartAtLessThanAndEndAtGreaterThanAndIdNot(
            UUID doctorId, AppointmentStatus excludedStatus, LocalDateTime endAt, LocalDateTime startAt, UUID id);
}
