package com.ybenhaddou.inventory.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Entité JPA représentant un article d'inventaire en base de données.
 * <p>
 * Mappée sur la table {@code inventory_items}.
 * Le {@code productId} est la clé primaire naturelle (pas d'UUID généré).
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@NoArgsConstructor
public class InventoryItemEntity {

    /** Identifiant fonctionnel du produit (clé primaire). */
    @Id
    @Column(name = "product_id", nullable = false, length = 100)
    private String productId;

    /** Nom descriptif du produit. */
    @Column(name = "product_name", nullable = false, length = 255)
    private String productName;

    /** Quantité disponible à la vente (non réservée). */
    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    /** Quantité actuellement réservée. */
    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    /** Horodatage de la dernière modification. */
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
