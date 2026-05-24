package com.ybenhaddou.payment.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentFailedEvent(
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
        String currency,
        String failureReason
    ) {}

    public static PaymentFailedEvent create(UUID paymentId, UUID orderId, BigDecimal amount,
                                            String currency, String failureReason,
                                            UUID correlationId, UUID causationId) {
        return new PaymentFailedEvent(
            UUID.randomUUID(),
            "PaymentFailedEvent",
            "1.0",
            orderId,
            Instant.now(),
            correlationId,
            causationId,
            new PaymentPayload(paymentId, orderId, amount, currency, failureReason)
        );
    }
}
