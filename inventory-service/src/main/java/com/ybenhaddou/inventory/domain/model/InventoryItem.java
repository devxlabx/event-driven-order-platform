package com.ybenhaddou.inventory.domain.model;

import java.time.Instant;

/**
 * Agrégat de domaine représentant le stock d'un produit.
 * <p>
 * Encapsule la logique métier de réservation et de libération de stock.
 * Le productId est la clé primaire naturelle (identifiant fonctionnel du produit).
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public class InventoryItem {

    /** Identifiant fonctionnel du produit (clé primaire). */
    private String productId;

    /** Nom descriptif du produit. */
    private String productName;

    /** Quantité disponible à la vente (non réservée). */
    private int availableQuantity;

    /** Quantité actuellement réservée (commandes en cours de traitement). */
    private int reservedQuantity;

    /** Horodatage de la dernière modification. */
    private Instant updatedAt;

    public InventoryItem() {
    }

    public InventoryItem(String productId, String productName, int availableQuantity) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du produit est obligatoire");
        }
        if (availableQuantity < 0) {
            throw new IllegalArgumentException("La quantité disponible ne peut pas être négative");
        }
        this.productId = productId;
        this.productName = productName;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
        this.updatedAt = Instant.now();
    }

    /**
     * Réserve une quantité de stock pour une commande.
     * <p>
     * Décrémente la quantité disponible et incrémente la quantité réservée.
     * Lève une exception si le stock est insuffisant.
     * </p>
     *
     * @param quantite quantité à réserver
     * @throws IllegalArgumentException si la quantité est invalide
     * @throws StockInsuffisantException si le stock disponible est insuffisant
     */
    public void reserverStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à réserver doit être supérieure à zéro");
        }
        if (this.availableQuantity < quantite) {
            throw new StockInsuffisantException(
                    String.format("Stock insuffisant pour le produit '%s' : disponible=%d, demandé=%d",
                            productId, availableQuantity, quantite));
        }
        this.availableQuantity -= quantite;
        this.reservedQuantity += quantite;
        this.updatedAt = Instant.now();
    }

    /**
     * Libère une quantité de stock précédemment réservée.
     * <p>
     * Utilisé lors d'une annulation de commande ou d'un échec de paiement.
     * Remet la quantité dans le stock disponible.
     * </p>
     *
     * @param quantite quantité à libérer
     * @throws IllegalArgumentException si la quantité dépasse le stock réservé
     */
    public void libererStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à libérer doit être supérieure à zéro");
        }
        int aLiberer = Math.min(quantite, this.reservedQuantity);
        this.reservedQuantity -= aLiberer;
        this.availableQuantity += aLiberer;
        this.updatedAt = Instant.now();
    }

    /**
     * Calcule le stock total (disponible + réservé).
     *
     * @return quantité totale en stock
     */
    public int getQuantiteTotale() {
        return availableQuantity + reservedQuantity;
    }

    /**
     * Vérifie si une quantité donnée est disponible.
     *
     * @param quantite quantité souhaitée
     * @return true si le stock est suffisant
     */
    public boolean estDisponible(int quantite) {
        return this.availableQuantity >= quantite;
    }

    // --- Getters et Setters ---

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(int reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    // --- Exception métier interne ---

    /**
     * Exception levée lorsque le stock est insuffisant pour satisfaire une réservation.
     */
    public static class StockInsuffisantException extends RuntimeException {
        public StockInsuffisantException(String message) {
            super(message);
        }
    }
}
