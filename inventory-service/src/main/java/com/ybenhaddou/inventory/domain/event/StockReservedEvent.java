package com.ybenhaddou.inventory.domain.event;

import java.util.List;
import java.util.UUID;

/**
 * Événement émis lorsque le stock a été réservé avec succès pour une commande.
 * <p>
 * Consommé par le payment-service pour déclencher le processus de paiement.
 * Fait partie de la saga de traitement de commande.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public record StockReservedEvent(
        UUID orderId,
        UUID customerId,
        List<LigneReservee> lignesReservees
) {
    public static final String EVENT_TYPE = "StockReservedEvent";
    public static final String EVENT_VERSION = "1.0";

    /**
     * Représente une ligne de réservation pour un produit donné.
     *
     * @param productId identifiant du produit réservé
     * @param quantite  quantité réservée
     */
    public record LigneReservee(String productId, int quantite) {
    }
}
