package tn.esprit.appointment.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.appointment.dto.ReminderRequest;
import tn.esprit.appointment.entity.Appointment;
import tn.esprit.appointment.entity.AppointmentStatus;
import tn.esprit.appointment.entity.Reminder;
import tn.esprit.appointment.entity.ReminderChannel;
import tn.esprit.appointment.exception.BadRequestException;
import tn.esprit.appointment.exception.ConflictException;
import tn.esprit.appointment.exception.ResourceNotFoundException;
import tn.esprit.appointment.repository.ReminderRepository;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final AppointmentService appointmentService;

    public ReminderService(ReminderRepository reminderRepository, AppointmentService appointmentService) {
        this.reminderRepository = reminderRepository;
        this.appointmentService = appointmentService;
    }

    /** Ajouter un rappel a un rendez-vous existant */
    public Reminder create(UUID appointmentId, ReminderRequest request) {
        Appointment appointment = appointmentService.getById(appointmentId); // 404 si introuvable
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ConflictException("Impossible d'ajouter un rappel a un rendez-vous annule");
        }
        validateRemindAt(appointment, request);

        Reminder reminder = new Reminder();
        apply(reminder, request);
        reminder.setAppointment(appointment);
        appointment.getReminders().add(reminder);
        return reminderRepository.save(reminder);
    }

    /** Afficher tout */
    @Transactional(readOnly = true)
    public List<Reminder> getAll() {
        return reminderRepository.findAll();
    }

    /** Afficher un */
    @Transactional(readOnly = true)
    public Reminder getById(UUID id) {
        return reminderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rappel introuvable : " + id));
    }

    /** Afficher les rappels d'un rendez-vous */
    @Transactional(readOnly = true)
    public List<Reminder> getByAppointment(UUID appointmentId) {
        appointmentService.getById(appointmentId); // 404 si le RDV n'existe pas
        return reminderRepository.findByAppointmentId(appointmentId);
    }

    /** Modifier */
    public Reminder update(UUID id, ReminderRequest request) {
        Reminder reminder = getById(id);
        validateRemindAt(reminder.getAppointment(), request);
        apply(reminder, request);
        return reminderRepository.save(reminder);
    }

    /** Supprimer */
    public void delete(UUID id) {
        Reminder reminder = getById(id);
        reminder.getAppointment().getReminders().remove(reminder);
        reminderRepository.delete(reminder);
    }

    // ================= Outils =================

    private void validateRemindAt(Appointment appointment, ReminderRequest request) {
        if (!request.remindAt().isBefore(appointment.getStartAt())) {
            throw new BadRequestException("remindAt doit etre avant le debut du rendez-vous ("
                    + appointment.getStartAt() + ")");
        }
    }

    private void apply(Reminder reminder, ReminderRequest request) {
        reminder.setMessage(request.message());
        reminder.setRemindAt(request.remindAt());
        reminder.setChannel(request.channel() != null ? request.channel() : ReminderChannel.EMAIL);
        reminder.setSent(request.sent() != null && request.sent());
    }
}
