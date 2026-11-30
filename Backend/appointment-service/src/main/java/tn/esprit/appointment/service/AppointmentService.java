package tn.esprit.appointment.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.appointment.dto.AppointmentRequest;
import tn.esprit.appointment.entity.Appointment;
import tn.esprit.appointment.entity.AppointmentStatus;
import tn.esprit.appointment.exception.BadRequestException;
import tn.esprit.appointment.exception.ConflictException;
import tn.esprit.appointment.exception.ResourceNotFoundException;
import tn.esprit.appointment.repository.AppointmentRepository;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    // ================= CRUD =================

    /** Ajouter (bookAppointment) */
    public Appointment create(AppointmentRequest request) {
        validateDates(request);
        if (appointmentRepository.existsByDoctorIdAndStatusNotAndStartAtLessThanAndEndAtGreaterThan(
                request.doctorId(), AppointmentStatus.CANCELLED, request.endAt(), request.startAt())) {
            throw new ConflictException("Le medecin a deja un rendez-vous sur ce creneau");
        }
        Appointment appointment = new Appointment();
        apply(appointment, request);
        appointment.setStatus(AppointmentStatus.PENDING);
        return appointmentRepository.save(appointment);
    }

    /** Afficher tout */
    @Transactional(readOnly = true)
    public List<Appointment> getAll() {
        return appointmentRepository.findAll();
    }

    /** Afficher un */
    @Transactional(readOnly = true)
    public Appointment getById(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rendez-vous introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public List<Appointment> getByPatient(UUID patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getByDoctor(UUID doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    /** Modifier */
    public Appointment update(UUID id, AppointmentRequest request) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new ConflictException("Impossible de modifier un rendez-vous " + appointment.getStatus());
        }
        validateDates(request);
        if (appointmentRepository.existsByDoctorIdAndStatusNotAndStartAtLessThanAndEndAtGreaterThanAndIdNot(
                request.doctorId(), AppointmentStatus.CANCELLED, request.endAt(), request.startAt(), id)) {
            throw new ConflictException("Le medecin a deja un rendez-vous sur ce creneau");
        }
        apply(appointment, request);
        return appointmentRepository.save(appointment);
    }

    /** Supprimer (les rappels lies sont supprimes en cascade) */
    public void delete(UUID id) {
        Appointment appointment = getById(id);
        appointmentRepository.delete(appointment);
    }

    // ================= Changements de statut =================

    public Appointment confirm(UUID id) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new ConflictException("Seul un rendez-vous PENDING peut etre confirme (statut actuel : "
                    + appointment.getStatus() + ")");
        }
        appointment.confirm();
        return appointmentRepository.save(appointment);
    }

    public Appointment cancel(UUID id) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new ConflictException("Impossible d'annuler un rendez-vous " + appointment.getStatus());
        }
        appointment.cancel();
        return appointmentRepository.save(appointment);
    }

    public Appointment complete(UUID id) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new ConflictException("Seul un rendez-vous CONFIRMED peut etre termine (statut actuel : "
                    + appointment.getStatus() + ")");
        }
        appointment.complete();
        return appointmentRepository.save(appointment);
    }

    // ================= Outils =================

    private void validateDates(AppointmentRequest request) {
        if (!request.endAt().isAfter(request.startAt())) {
            throw new BadRequestException("endAt doit etre apres startAt");
        }
    }

    private void apply(Appointment appointment, AppointmentRequest request) {
        appointment.setPatientId(request.patientId());
        appointment.setDoctorId(request.doctorId());
        appointment.setStartAt(request.startAt());
        appointment.setEndAt(request.endAt());
        appointment.setReason(request.reason());
    }
}
