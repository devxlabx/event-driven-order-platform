package com.ybenhaddou.order.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Événement émis lorsque la commande est confirmée (saga complète avec succès).
 *
 * @author Yassim BEN HADDOU
 */
public record OrderConfirmedEvent(
        UUID orderId,
        UUID customerId,
        BigDecimal totalAmount,
        String currency
) {
    public static final String EVENT_TYPE = "OrderConfirmedEvent";
    public static final String EVENT_VERSION = "1.0";
}
