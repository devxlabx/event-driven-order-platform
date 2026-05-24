package com.ybenhaddou.payment.infrastructure.kafka.consumer;

import com.ybenhaddou.payment.domain.port.in.ProcessPaymentUseCase;
import com.ybenhaddou.payment.domain.port.out.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Component
public class StockEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StockEventConsumer.class);

    private final ProcessPaymentUseCase processPaymentUseCase;
    private final ProcessedEventRepository processedEventRepository;

    public StockEventConsumer(ProcessPaymentUseCase processPaymentUseCase,
                              ProcessedEventRepository processedEventRepository) {
        this.processPaymentUseCase = processPaymentUseCase;
        this.processedEventRepository = processedEventRepository;
    }

    @KafkaListener(topics = "inventory.events", groupId = "payment-service")
    public void handleInventoryEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");

        if (!"StockReservedEvent".equals(eventType)) {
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
            BigDecimal totalAmount = new BigDecimal(payload.get("totalAmount").toString());
            String currency = (String) payload.get("currency");

            log.info("Traitement StockReservedEvent pour commande {}", orderId);

            processPaymentUseCase.processPayment(orderId, totalAmount, currency, correlationId, causationId);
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
