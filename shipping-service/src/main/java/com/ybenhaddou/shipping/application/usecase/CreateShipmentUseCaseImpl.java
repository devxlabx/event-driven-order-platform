package com.ybenhaddou.shipping.application.usecase;

import com.ybenhaddou.shipping.domain.event.ShippingCreatedEvent;
import com.ybenhaddou.shipping.domain.model.Shipment;
import com.ybenhaddou.shipping.domain.port.in.CreateShipmentUseCase;
import com.ybenhaddou.shipping.domain.port.out.ShipmentRepository;
import com.ybenhaddou.shipping.domain.port.out.ShippingEventPublisher;
import com.ybenhaddou.shipping.domain.service.ShippingDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateShipmentUseCaseImpl implements CreateShipmentUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateShipmentUseCaseImpl.class);

    private final ShippingDomainService shippingDomainService;
    private final ShipmentRepository shipmentRepository;
    private final ShippingEventPublisher eventPublisher;

    public CreateShipmentUseCaseImpl(ShippingDomainService shippingDomainService,
                                     ShipmentRepository shipmentRepository,
                                     ShippingEventPublisher eventPublisher) {
        this.shippingDomainService = shippingDomainService;
        this.shipmentRepository = shipmentRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Shipment createShipment(UUID orderId, UUID correlationId, UUID causationId) {
        MDC.put("correlationId", correlationId.toString());

        log.info("Création de l'expédition pour la commande {}", orderId);

        Shipment shipment = shippingDomainService.createShipment(orderId);
        Shipment savedShipment = shipmentRepository.save(shipment);

        ShippingCreatedEvent event = ShippingCreatedEvent.create(
            savedShipment.getId(),
            orderId,
            savedShipment.getCarrier(),
            savedShipment.getTrackingNumber(),
            correlationId,
            causationId
        );
        eventPublisher.publish(event);

        log.info("Expédition créée: {} - Transporteur: {} - Suivi: {}",
            savedShipment.getId(), savedShipment.getCarrier(), savedShipment.getTrackingNumber());

        return savedShipment;
    }
}
