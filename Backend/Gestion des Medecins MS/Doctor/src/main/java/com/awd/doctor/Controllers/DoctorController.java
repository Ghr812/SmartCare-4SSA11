package com.awd.doctor.Controllers;

import com.awd.doctor.DTOS.DoctorRequest;
import com.awd.doctor.DTOS.DoctorResponse;
import com.awd.doctor.Services.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // AJOUTER : POST /api/doctors
    @PostMapping
    public ResponseEntity<DoctorResponse> createDoctor(@Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.registerDoctor(request));
    }

    // AFFICHER : GET /api/doctors   ou   GET /api/doctors?specialty=Cardiologie
    @GetMapping
    public List<DoctorResponse> getDoctors(@RequestParam(required = false) String specialty) {
        if (specialty != null && !specialty.isBlank()) {
            return doctorService.searchBySpecialty(specialty);
        }
        return doctorService.findAll();
    }

    // AFFICHER UN : GET /api/doctors/{id}
    @GetMapping("/{id}")
    public DoctorResponse getDoctor(@PathVariable UUID id) {
        return doctorService.findDoctor(id);
    }

    // RECHERCHE : GET /api/doctors/specialty/{specialty}
    @GetMapping("/specialty/{specialty}")
    public List<DoctorResponse> searchBySpecialty(@PathVariable String specialty) {
        return doctorService.searchBySpecialty(specialty);
    }

    // RECHERCHE : GET /api/doctors/user/{userId}  (lien avec USER-SERVICE)
    @GetMapping("/user/{userId}")
    public DoctorResponse getByUserId(@PathVariable UUID userId) {
        return doctorService.findByUserId(userId);
    }

    // MODIFIER : PUT /api/doctors/{id}
    @PutMapping("/{id}")
    public DoctorResponse updateDoctor(@PathVariable UUID id, @Valid @RequestBody DoctorRequest request) {
        return doctorService.updateDoctor(id, request);
    }

    // SUPPRIMER : DELETE /api/doctors/{id}  (supprime aussi ses disponibilites)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable UUID id) {
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }
}
