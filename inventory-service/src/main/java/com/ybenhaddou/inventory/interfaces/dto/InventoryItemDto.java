package com.ybenhaddou.inventory.interfaces.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * DTO de réponse représentant un article d'inventaire.
 * <p>
 * Exposé via l'API REST GET /api/inventory et GET /api/inventory/{productId}.
 * </p>
 *
 * @param productId          identifiant unique du produit
 * @param productName        nom descriptif du produit
 * @param availableQuantity  quantité disponible à la vente
 * @param reservedQuantity   quantité actuellement réservée
 * @param totalQuantity      quantité totale en stock (disponible + réservée)
 * @param updatedAt          horodatage de la dernière modification
 * @author Yassim BEN HADDOU
 */
@Schema(description = "Représentation d'un article d'inventaire")
public record InventoryItemDto(

        @Schema(description = "Identifiant unique du produit", example = "PROD-001")
        String productId,

        @Schema(description = "Nom descriptif du produit", example = "Laptop Pro 15\"")
        String productName,

        @Schema(description = "Quantité disponible à la vente", example = "45")
        int availableQuantity,

        @Schema(description = "Quantité actuellement réservée par des commandes en cours", example = "5")
        int reservedQuantity,

        @Schema(description = "Quantité totale en stock", example = "50")
        int totalQuantity,

        @Schema(description = "Horodatage de la dernière modification")
        Instant updatedAt
) {
}
