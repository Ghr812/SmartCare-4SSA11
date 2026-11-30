package tn.esprit.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.pharmacy.entity.Medicine;

import java.util.List;
import java.util.UUID;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, UUID> {

    // findByNameContaining() du diagramme : recherche par mot-clé, insensible à la casse
    List<Medicine> findByNameContainingIgnoreCase(String keyword);
}
