package com.ybenhaddou.shipping.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ShippingCreatedEvent(
    UUID eventId,
    String eventType,
    String eventVersion,
    UUID aggregateId,
    Instant occurredAt,
    UUID correlationId,
    UUID causationId,
    ShippingPayload payload
) {
    public record ShippingPayload(
        UUID shipmentId,
        UUID orderId,
        String carrier,
        String trackingNumber
    ) {}

    public static ShippingCreatedEvent create(UUID shipmentId, UUID orderId, String carrier,
                                               String trackingNumber, UUID correlationId, UUID causationId) {
        return new ShippingCreatedEvent(
            UUID.randomUUID(),
            "ShippingCreatedEvent",
            "1.0",
            orderId,
            Instant.now(),
            correlationId,
            causationId,
            new ShippingPayload(shipmentId, orderId, carrier, trackingNumber)
        );
    }
}
