package com.ybenhaddou.payment.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentAuthorizedEvent(
    UUID eventId,
    String eventType,
    String eventVersion,
    UUID aggregateId,
    Instant occurredAt,
    UUID correlationId,
    UUID causationId,
    PaymentPayload payload
) {
    public record PaymentPayload(
        UUID paymentId,
        UUID orderId,
        BigDecimal amount,
        String currency
    ) {}

    public static PaymentAuthorizedEvent create(UUID paymentId, UUID orderId, BigDecimal amount,
                                                 String currency, UUID correlationId, UUID causationId) {
        return new PaymentAuthorizedEvent(
            UUID.randomUUID(),
            "PaymentAuthorizedEvent",
            "1.0",
            orderId,
            Instant.now(),
            correlationId,
            causationId,
            new PaymentPayload(paymentId, orderId, amount, currency)
        );
    }
}
