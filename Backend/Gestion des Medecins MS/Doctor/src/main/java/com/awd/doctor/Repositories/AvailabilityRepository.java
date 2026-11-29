package com.awd.doctor.Repositories;

import com.awd.doctor.Entities.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AvailabilityRepository extends JpaRepository<DoctorAvailability, UUID> {

    /** Disponibilites d'un medecin (propriete doctor.id). */
    List<DoctorAvailability> findByDoctorId(UUID doctorId);

    void deleteByDoctorId(UUID doctorId);
}
