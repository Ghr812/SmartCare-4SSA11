package com.awd.doctor.Services;

import com.awd.doctor.DTOS.DoctorRequest;
import com.awd.doctor.DTOS.DoctorResponse;
import com.awd.doctor.Entities.Doctor;
import com.awd.doctor.Exceptions.ConflictException;
import com.awd.doctor.Exceptions.ResourceNotFoundException;
import com.awd.doctor.Repositories.AvailabilityRepository;
import com.awd.doctor.Repositories.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final AvailabilityRepository availabilityRepository;

    public DoctorServiceImpl(DoctorRepository doctorRepository, AvailabilityRepository availabilityRepository) {
        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
    }

    @Override
    public DoctorResponse registerDoctor(DoctorRequest request) {
        if (doctorRepository.existsByUserId(request.userId())) {
            throw new ConflictException("A doctor already exists for user " + request.userId());
        }
        if (doctorRepository.existsByLicenseNumber(request.licenseNumber())) {
            throw new ConflictException("License number " + request.licenseNumber() + " is already used");
        }
        Doctor doctor = new Doctor();
        copy(request, doctor);
        return toResponse(doctorRepository.save(doctor));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponse> findAll() {
        return doctorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponse findDoctor(UUID id) {
        return toResponse(getDoctor(id));
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponse findByUserId(UUID userId) {
        return doctorRepository.findByUserId(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor for user", userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponse> searchBySpecialty(String specialty) {
        return doctorRepository.findBySpecialtyIgnoreCase(specialty).stream().map(this::toResponse).toList();
    }

    @Override
    public DoctorResponse updateDoctor(UUID id, DoctorRequest request) {
        Doctor doctor = getDoctor(id);
        if (doctorRepository.existsByUserIdAndIdNot(request.userId(), id)) {
            throw new ConflictException("A doctor already exists for user " + request.userId());
        }
        if (doctorRepository.existsByLicenseNumberAndIdNot(request.licenseNumber(), id)) {
            throw new ConflictException("License number " + request.licenseNumber() + " is already used");
        }
        copy(request, doctor);
        return toResponse(doctorRepository.save(doctor));
    }

    @Override
    public void deleteDoctor(UUID id) {
        Doctor doctor = getDoctor(id);
        availabilityRepository.deleteByDoctorId(id); // un medecin supprime n'a plus de disponibilites
        doctorRepository.delete(doctor);
    }

    // ----- utilitaires -----

    Doctor getDoctor(UUID id) {
        return doctorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Doctor", id));
    }

    private void copy(DoctorRequest request, Doctor doctor) {
        doctor.setUserId(request.userId());
        doctor.setLicenseNumber(request.licenseNumber());
        doctor.setConsultationFee(request.consultationFee());
        doctor.setSpecialty(request.specialty());
    }

    private DoctorResponse toResponse(Doctor d) {
        return new DoctorResponse(d.getId(), d.getUserId(), d.getLicenseNumber(),
                d.getConsultationFee(), d.getSpecialty());
    }
}
