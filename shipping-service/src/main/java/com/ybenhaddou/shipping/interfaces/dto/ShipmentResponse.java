package com.ybenhaddou.shipping.interfaces.dto;

import java.time.Instant;
import java.util.UUID;

public record ShipmentResponse(
    UUID id,
    UUID orderId,
    String status,
    String carrier,
    String trackingNumber,
    Instant createdAt
) {}
