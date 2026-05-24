package com.ybenhaddou.inventory.domain.event;

import java.util.UUID;

/**
 * Événement émis lorsque la réservation de stock a échoué (stock insuffisant).
 * <p>
 * Consommé par le order-service pour annuler la commande (compensation saga).
 * Déclenche le rollback de la saga de traitement de commande.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public record StockReservationFailedEvent(
        UUID orderId,
        UUID customerId,
        String raison,
        String productIdManquant
) {
    public static final String EVENT_TYPE = "StockReservationFailedEvent";
    public static final String EVENT_VERSION = "1.0";
}
