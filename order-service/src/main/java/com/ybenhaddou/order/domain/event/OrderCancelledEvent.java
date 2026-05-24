package com.ybenhaddou.order.domain.event;

import java.util.UUID;

/**
 * Événement émis lorsque la commande est annulée (échec dans la saga).
 * <p>
 * Peut être dû à une réservation de stock échouée ou un paiement refusé.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public record OrderCancelledEvent(
        UUID orderId,
        UUID customerId,
        String raison
) {
    public static final String EVENT_TYPE = "OrderCancelledEvent";
    public static final String EVENT_VERSION = "1.0";
}
