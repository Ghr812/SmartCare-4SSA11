package tn.esprit.pharmacy.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.pharmacy.entity.Medicine;
import tn.esprit.pharmacy.service.MedicineService;

import java.util.List;
import java.util.UUID;

/**
 * CRUD Medicine
 *  POST   /api/medicines                         -> ajouter       (201, 400)
 *  GET    /api/medicines                         -> afficher tout (200)
 *  GET    /api/medicines/{id}                    -> afficher un   (200, 404)
 *  GET    /api/medicines/search?keyword=doli     -> rechercher    (200, 400)
 *  PUT    /api/medicines/{id}                    -> modifier      (200, 400, 404)
 *  DELETE /api/medicines/{id}                    -> supprimer     (204, 404)
 */
@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "*")
@Tag(name = "Medicines", description = "CRUD et recherche pour gérer les médicaments")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @PostMapping
    @Operation(summary = "Ajouter un médicament")
    public ResponseEntity<Medicine> addMedicine(@Valid @RequestBody Medicine medicine) {
        return ResponseEntity.status(HttpStatus.CREATED).body(medicineService.addMedicine(medicine));
    }

    @GetMapping
    @Operation(summary = "Afficher tous les médicaments")
    public List<Medicine> getAllMedicines() {
        return medicineService.findAllMedicines();
    }

    // déclaré avant /{id} pour la lisibilité ; Spring privilégie de toute façon le chemin littéral
    @GetMapping("/search")
    @Operation(summary = "Rechercher un médicament par mot-clé")
    public ResponseEntity<List<Medicine>> searchMedicine(@RequestParam String keyword) {
        if (keyword.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(medicineService.searchMedicine(keyword));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Afficher un médicament par ID")
    public Medicine getMedicine(@PathVariable UUID id) {
        return medicineService.findMedicine(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un médicament")
    public Medicine updateMedicine(@PathVariable UUID id, @Valid @RequestBody Medicine medicine) {
        return medicineService.updateMedicine(id, medicine);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un médicament")
    public ResponseEntity<Void> deleteMedicine(@PathVariable UUID id) {
        medicineService.deleteMedicine(id);
        return ResponseEntity.noContent().build();
    }
}
