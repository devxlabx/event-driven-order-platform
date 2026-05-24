package com.ybenhaddou.order.interfaces.dto;

import com.ybenhaddou.order.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO de réponse représentant une commande.
 *
 * @author Yassim BEN HADDOU
 */
public record OrderResponse(
        UUID id,
        UUID customerId,
        OrderStatus status,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt,
        Instant updatedAt
) {
    /**
     * DTO pour un article de commande dans la réponse.
     */
    public record OrderItemResponse(
            String productId,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {}
}
