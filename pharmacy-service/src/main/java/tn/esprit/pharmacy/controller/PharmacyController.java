package tn.esprit.pharmacy.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.pharmacy.entity.Pharmacy;
import tn.esprit.pharmacy.service.PharmacyService;

import java.util.List;
import java.util.UUID;

/**
 * CRUD Pharmacy
 *  POST   /api/pharmacies        -> ajouter      (201, 400, 409)
 *  GET    /api/pharmacies        -> afficher tout (200)
 *  GET    /api/pharmacies/{id}   -> afficher une (200, 404)
 *  PUT    /api/pharmacies/{id}   -> modifier     (200, 400, 404, 409)
 *  DELETE /api/pharmacies/{id}   -> supprimer    (204, 404)
 */
@RestController
@RequestMapping("/api/pharmacies")
@CrossOrigin(origins = "*")
@Tag(name = "Pharmacies", description = "CRUD pour gérer les pharmacies")
public class PharmacyController {

    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @PostMapping
    @Operation(summary = "Ajouter une pharmacie")
    public ResponseEntity<Pharmacy> createPharmacy(@Valid @RequestBody Pharmacy pharmacy) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pharmacyService.createPharmacy(pharmacy));
    }

    @GetMapping
    @Operation(summary = "Afficher toutes les pharmacies")
    public List<Pharmacy> getAllPharmacies() {
        return pharmacyService.findAllPharmacies();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher une pharmacie par ID")
    public Pharmacy getPharmacy(@PathVariable UUID id) {
        return pharmacyService.findPharmacy(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une pharmacie")
    public Pharmacy updatePharmacy(@PathVariable UUID id, @Valid @RequestBody Pharmacy pharmacy) {
        return pharmacyService.updatePharmacy(id, pharmacy);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une pharmacie")
    public ResponseEntity<Void> deletePharmacy(@PathVariable UUID id) {
        pharmacyService.deletePharmacy(id);
        return ResponseEntity.noContent().build();
    }
}
