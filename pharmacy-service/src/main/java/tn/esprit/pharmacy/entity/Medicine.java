package tn.esprit.pharmacy.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entité Medicine (voir diagramme de classes Pharmacie).
 * id : UUID, name, dosage, price : Decimal
 */
@Entity
@Table(name = "medicines")
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Identifiant unique généré automatiquement")
    private UUID id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    @Schema(example = "Doliprane", description = "Nom du médicament")
    private String name;

    @NotBlank(message = "Le dosage est obligatoire (ex : 500 mg)")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    @Schema(example = "1000 mg", description = "Dosage du médicament")
    private String dosage;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être supérieur à 0")
    @Column(nullable = false, precision = 10, scale = 3)
    @Schema(example = "3.500", description = "Prix du médicament (> 0)")
    private BigDecimal price;

    public Medicine() {
    }

    public Medicine(String name, String dosage, BigDecimal price) {
        this.name = name;
        this.dosage = dosage;
        this.price = price;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
