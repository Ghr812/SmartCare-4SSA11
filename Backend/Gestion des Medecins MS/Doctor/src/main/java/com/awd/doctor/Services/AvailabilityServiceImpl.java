package com.awd.doctor.Services;

import com.awd.doctor.DTOS.AvailabilityCheckResponse;
import com.awd.doctor.DTOS.AvailabilityRequest;
import com.awd.doctor.DTOS.AvailabilityResponse;
import com.awd.doctor.Entities.Doctor;
import com.awd.doctor.Entities.DoctorAvailability;
import com.awd.doctor.Exceptions.BadRequestException;
import com.awd.doctor.Exceptions.ConflictException;
import com.awd.doctor.Exceptions.ResourceNotFoundException;
import com.awd.doctor.Repositories.AvailabilityRepository;
import com.awd.doctor.Repositories.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class AvailabilityServiceImpl implements AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final DoctorRepository doctorRepository;

    public AvailabilityServiceImpl(AvailabilityRepository availabilityRepository, DoctorRepository doctorRepository) {
        this.availabilityRepository = availabilityRepository;
        this.doctorRepository = doctorRepository;
    }

    @Override
    public AvailabilityResponse addAvailability(UUID doctorId, AvailabilityRequest request) {
        Doctor doctor = getDoctor(doctorId);
        String day = normalizeDay(request.dayOfWeek());
        checkTimes(request.startTime(), request.endTime());
        checkNoOverlap(doctorId, day, request.startTime(), request.endTime(), null);

        DoctorAvailability availability = new DoctorAvailability();
        availability.setDoctor(doctor);
        availability.setDayOfWeek(day);
        availability.setStartTime(request.startTime());
        availability.setEndTime(request.endTime());
        return toResponse(availabilityRepository.save(availability));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getAvailability(UUID doctorId) {
        getDoctor(doctorId); // 404 si le medecin n'existe pas
        return availabilityRepository.findByDoctorId(doctorId).stream()
                .sorted(Comparator
                        .comparing((DoctorAvailability a) -> DayOfWeek.valueOf(a.getDayOfWeek()))
                        .thenComparing(DoctorAvailability::getStartTime))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse findById(UUID id) {
        return toResponse(getAvailabilityEntity(id));
    }

    @Override
    public AvailabilityResponse updateAvailability(UUID id, AvailabilityRequest request) {
        DoctorAvailability availability = getAvailabilityEntity(id);
        String day = normalizeDay(request.dayOfWeek());
        checkTimes(request.startTime(), request.endTime());
        checkNoOverlap(availability.getDoctor().getId(), day, request.startTime(), request.endTime(), id);

        availability.setDayOfWeek(day);
        availability.setStartTime(request.startTime());
        availability.setEndTime(request.endTime());
        return toResponse(availabilityRepository.save(availability));
    }

    @Override
    public void deleteAvailability(UUID id) {
        availabilityRepository.delete(getAvailabilityEntity(id));
    }

    /** Le medecin consulte-t-il a cette date et heure ? (debut inclus, fin exclue) */
    @Override
    @Transactional(readOnly = true)
    public AvailabilityCheckResponse isAvailable(UUID doctorId, LocalDateTime dateTime) {
        getDoctor(doctorId);
        String day = dateTime.getDayOfWeek().name();
        LocalTime time = dateTime.toLocalTime();
        boolean available = availabilityRepository.findByDoctorId(doctorId).stream()
                .anyMatch(a -> a.getDayOfWeek().equals(day)
                        && !time.isBefore(a.getStartTime())
                        && time.isBefore(a.getEndTime()));
        return new AvailabilityCheckResponse(doctorId, dateTime, available);
    }

    // ----- regles metier -----

    private void checkTimes(LocalTime start, LocalTime end) {
        if (!start.isBefore(end)) {
            throw new BadRequestException("startTime must be before endTime");
        }
    }

    /** Deux creneaux du meme medecin, le meme jour, ne doivent pas se chevaucher. */
    private void checkNoOverlap(UUID doctorId, String day, LocalTime start, LocalTime end, UUID excludeId) {
        boolean overlap = availabilityRepository.findByDoctorId(doctorId).stream()
                .filter(a -> excludeId == null || !a.getId().equals(excludeId))
                .anyMatch(a -> a.getDayOfWeek().equals(day)
                        && a.getStartTime().isBefore(end)
                        && start.isBefore(a.getEndTime()));
        if (overlap) {
            throw new ConflictException("This slot overlaps an existing availability on " + day);
        }
    }

    private String normalizeDay(String day) {
        return day.trim().toUpperCase(Locale.ROOT);
    }

    private Doctor getDoctor(UUID doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", doctorId));
    }

    private DoctorAvailability getAvailabilityEntity(UUID id) {
        return availabilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Availability", id));
    }

    private AvailabilityResponse toResponse(DoctorAvailability a) {
        return new AvailabilityResponse(a.getId(), a.getDoctor().getId(), a.getDayOfWeek(),
                a.getStartTime(), a.getEndTime());
    }
}
