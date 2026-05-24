package com.ybenhaddou.shipping.domain.port.in;

import com.ybenhaddou.shipping.domain.model.Shipment;

import java.util.UUID;

public interface CreateShipmentUseCase {
    Shipment createShipment(UUID orderId, UUID correlationId, UUID causationId);
}
