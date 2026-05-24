package com.ybenhaddou.shipping.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Shipment {
    private final UUID id;
    private final UUID orderId;
    private ShipmentStatus status;
    private final String carrier;
    private final String trackingNumber;
    private final Instant createdAt;

    public Shipment(UUID id, UUID orderId, ShipmentStatus status, String carrier,
                    String trackingNumber, Instant createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.status = status;
        this.carrier = carrier;
        this.trackingNumber = trackingNumber;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public ShipmentStatus getStatus() { return status; }
    public String getCarrier() { return carrier; }
    public String getTrackingNumber() { return trackingNumber; }
    public Instant getCreatedAt() { return createdAt; }

    public void markShipped() {
        this.status = ShipmentStatus.SHIPPED;
    }

    public void markDelivered() {
        this.status = ShipmentStatus.DELIVERED;
    }
}
