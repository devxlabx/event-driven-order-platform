package com.ybenhaddou.shipping.domain.service;

import com.ybenhaddou.shipping.domain.model.Shipment;
import com.ybenhaddou.shipping.domain.model.ShipmentStatus;

import java.time.Instant;
import java.util.Random;
import java.util.UUID;

public class ShippingDomainService {

    private static final String[] CARRIERS = {"Colissimo", "Chronopost", "DHL", "UPS", "FedEx"};
    private final Random random = new Random();

    public Shipment createShipment(UUID orderId) {
        String carrier = CARRIERS[random.nextInt(CARRIERS.length)];
        String trackingNumber = generateTrackingNumber(carrier);

        return new Shipment(
            UUID.randomUUID(),
            orderId,
            ShipmentStatus.CREATED,
            carrier,
            trackingNumber,
            Instant.now()
        );
    }

    private String generateTrackingNumber(String carrier) {
        String prefix = carrier.substring(0, 3).toUpperCase();
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return prefix + "-" + suffix;
    }
}
