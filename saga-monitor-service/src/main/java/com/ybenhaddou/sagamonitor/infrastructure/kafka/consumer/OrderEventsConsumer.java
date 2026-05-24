package com.ybenhaddou.sagamonitor.infrastructure.kafka.consumer;

import com.ybenhaddou.sagamonitor.domain.port.in.TrackSagaEventUseCase;
import com.ybenhaddou.sagamonitor.infrastructure.kafka.dto.SagaEventMessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consumer Kafka pour les événements de commande (OrderCreatedEvent, OrderConfirmedEvent, OrderCancelledEvent).
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OrderEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventsConsumer.class);
    private static final String SERVICE_NAME = "order-service";

    private final TrackSagaEventUseCase trackSagaEventUseCase;

    public OrderEventsConsumer(TrackSagaEventUseCase trackSagaEventUseCase) {
        this.trackSagaEventUseCase = trackSagaEventUseCase;
    }

    @KafkaListener(
            topics = "${kafka.topics.order-created}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommerOrderCreated(SagaEventMessageDto event) {
        traiter(event, SERVICE_NAME);
    }

    @KafkaListener(
            topics = "${kafka.topics.order-confirmed}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommerOrderConfirmed(SagaEventMessageDto event) {
        traiter(event, SERVICE_NAME);
    }

    @KafkaListener(
            topics = "${kafka.topics.order-cancelled}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommerOrderCancelled(SagaEventMessageDto event) {
        traiter(event, SERVICE_NAME);
    }

    /**
     * Traitement commun d'un événement de commande.
     */
    private void traiter(SagaEventMessageDto event, String serviceName) {
        log.info("[CONSUMER] Événement reçu - type={} eventId={} orderId={}",
                event.getEventType(), event.getEventId(), event.getAggregateId());
        try {
            trackSagaEventUseCase.traiterEvenement(
                    UUID.fromString(event.getAggregateId()),
                    event.getEventType(),
                    event.getEventId(),
                    serviceName,
                    buildPayload(event)
            );
        } catch (Exception e) {
            log.error("[CONSUMER] Erreur traitement {} - eventId={} : {}",
                    event.getEventType(), event.getEventId(), e.getMessage(), e);
            throw e;
        }
    }

    private String buildPayload(SagaEventMessageDto event) {
        return String.format("{\"eventId\":\"%s\",\"eventType\":\"%s\",\"aggregateId\":\"%s\",\"reason\":\"%s\"}",
                event.getEventId(), event.getEventType(), event.getAggregateId(),
                event.getReason() != null ? event.getReason() : "");
    }
}
