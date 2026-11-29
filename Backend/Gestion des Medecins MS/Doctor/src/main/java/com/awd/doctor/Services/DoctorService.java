package com.awd.doctor.Services;

import com.awd.doctor.DTOS.DoctorRequest;
import com.awd.doctor.DTOS.DoctorResponse;

import java.util.List;
import java.util.UUID;

public interface DoctorService {

    DoctorResponse registerDoctor(DoctorRequest request);

    List<DoctorResponse> findAll();

    DoctorResponse findDoctor(UUID id);

    DoctorResponse findByUserId(UUID userId);

    List<DoctorResponse> searchBySpecialty(String specialty);

    DoctorResponse updateDoctor(UUID id, DoctorRequest request);

    void deleteDoctor(UUID id);
}
