package tn.esprit.pharmacy.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.pharmacy.entity.Pharmacy;
import tn.esprit.pharmacy.exception.DuplicateResourceException;
import tn.esprit.pharmacy.exception.ResourceNotFoundException;
import tn.esprit.pharmacy.repository.PharmacyRepository;

import java.util.List;
import java.util.UUID;

/** Logique métier du CRUD Pharmacy */
@Service
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;

    public PharmacyService(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    // AJOUTER
    @Transactional
    public Pharmacy createPharmacy(Pharmacy pharmacy) {
        if (pharmacyRepository.existsByNameIgnoreCase(pharmacy.getName())) {
            throw new DuplicateResourceException("Une pharmacie nommée '" + pharmacy.getName() + "' existe déjà");
        }
        pharmacy.setId(null); // l'id est généré par la base
        return pharmacyRepository.save(pharmacy);
    }

    // AFFICHER (toutes)
    @Transactional(readOnly = true)
    public List<Pharmacy> findAllPharmacies() {
        return pharmacyRepository.findAll();
    }

    // AFFICHER (une)
    @Transactional(readOnly = true)
    public Pharmacy findPharmacy(UUID id) {
        return pharmacyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacie introuvable : " + id));
    }

    // MODIFIER
    @Transactional
    public Pharmacy updatePharmacy(UUID id, Pharmacy data) {
        Pharmacy existing = findPharmacy(id);
        if (pharmacyRepository.existsByNameIgnoreCaseAndIdNot(data.getName(), id)) {
            throw new DuplicateResourceException("Une pharmacie nommée '" + data.getName() + "' existe déjà");
        }
        existing.setName(data.getName());
        existing.setAddress(data.getAddress());
        existing.setPhone(data.getPhone());
        return pharmacyRepository.save(existing);
    }

    // SUPPRIMER
    @Transactional
    public void deletePharmacy(UUID id) {
        Pharmacy existing = findPharmacy(id);
        pharmacyRepository.delete(existing);
    }
}
