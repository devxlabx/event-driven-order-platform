package com.ybenhaddou.order.domain.event;

import com.ybenhaddou.order.domain.model.OrderItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Événement émis lors de la création d'une commande.
 * <p>
 * Déclenche la réservation de stock dans le inventory-service.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public record OrderCreatedEvent(
        UUID orderId,
        UUID customerId,
        List<OrderItem> items,
        BigDecimal totalAmount,
        String currency
) {
    public static final String EVENT_TYPE = "OrderCreatedEvent";
    public static final String EVENT_VERSION = "1.0";
}
