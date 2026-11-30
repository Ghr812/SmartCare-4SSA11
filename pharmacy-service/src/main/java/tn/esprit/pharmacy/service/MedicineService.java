package tn.esprit.pharmacy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.pharmacy.entity.Medicine;
import tn.esprit.pharmacy.exception.ResourceNotFoundException;
import tn.esprit.pharmacy.repository.MedicineRepository;

import java.util.List;
import java.util.UUID;

/** Logique métier du CRUD Medicine */
@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // AJOUTER
    @Transactional
    public Medicine addMedicine(Medicine medicine) {
        medicine.setId(null); // l'id est généré par la base
        return medicineRepository.save(medicine);
    }

    // AFFICHER (tous)
    @Transactional(readOnly = true)
    public List<Medicine> findAllMedicines() {
        return medicineRepository.findAll();
    }

    // AFFICHER (un)
    @Transactional(readOnly = true)
    public Medicine findMedicine(UUID id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Médicament introuvable : " + id));
    }

    // RECHERCHER par mot-clé (searchMedicine(keyword) du diagramme)
    @Transactional(readOnly = true)
    public List<Medicine> searchMedicine(String keyword) {
        return medicineRepository.findByNameContainingIgnoreCase(keyword.trim());
    }

    // MODIFIER
    @Transactional
    public Medicine updateMedicine(UUID id, Medicine data) {
        Medicine existing = findMedicine(id);
        existing.setName(data.getName());
        existing.setDosage(data.getDosage());
        existing.setPrice(data.getPrice());
        return medicineRepository.save(existing);
    }

    // SUPPRIMER
    @Transactional
    public void deleteMedicine(UUID id) {
        Medicine existing = findMedicine(id);
        medicineRepository.delete(existing);
    }
}
