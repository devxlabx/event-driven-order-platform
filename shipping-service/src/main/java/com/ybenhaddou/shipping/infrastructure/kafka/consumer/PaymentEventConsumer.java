package com.ybenhaddou.shipping.infrastructure.kafka.consumer;

import com.ybenhaddou.shipping.domain.port.in.CreateShipmentUseCase;
import com.ybenhaddou.shipping.domain.port.out.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final CreateShipmentUseCase createShipmentUseCase;
    private final ProcessedEventRepository processedEventRepository;

    public PaymentEventConsumer(CreateShipmentUseCase createShipmentUseCase,
                                ProcessedEventRepository processedEventRepository) {
        this.createShipmentUseCase = createShipmentUseCase;
        this.processedEventRepository = processedEventRepository;
    }

    @KafkaListener(topics = "payment.events", groupId = "shipping-service")
    public void handlePaymentEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");

        if (!"PaymentAuthorizedEvent".equals(eventType)) {
            return;
        }

        UUID eventId = UUID.fromString((String) event.get("eventId"));
        UUID correlationId = UUID.fromString((String) event.get("correlationId"));
        UUID causationId = eventId;

        MDC.put("correlationId", correlationId.toString());

        if (processedEventRepository.existsById(eventId)) {
            log.info("Événement {} déjà traité, ignoré", eventId);
            return;
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = (Map<String, Object>) event.get("payload");
            UUID orderId = UUID.fromString((String) payload.get("orderId"));

            log.info("Traitement PaymentAuthorizedEvent pour commande {}", orderId);

            createShipmentUseCase.createShipment(orderId, correlationId, causationId);
            processedEventRepository.save(eventId, eventType);

            log.info("Événement {} traité avec succès", eventId);
        } catch (Exception e) {
            log.error("Erreur lors du traitement de l'événement {}: {}", eventId, e.getMessage(), e);
            throw e;
        } finally {
            MDC.remove("correlationId");
        }
    }
}
