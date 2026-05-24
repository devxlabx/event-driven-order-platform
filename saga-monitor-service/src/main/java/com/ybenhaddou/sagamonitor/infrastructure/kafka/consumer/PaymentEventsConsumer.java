package com.ybenhaddou.sagamonitor.infrastructure.kafka.consumer;

import com.ybenhaddou.sagamonitor.domain.port.in.TrackSagaEventUseCase;
import com.ybenhaddou.sagamonitor.infrastructure.kafka.dto.SagaEventMessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consumer Kafka pour les événements de paiement (PaymentAuthorizedEvent, PaymentFailedEvent).
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class PaymentEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventsConsumer.class);
    private static final String SERVICE_NAME = "payment-service";

    private final TrackSagaEventUseCase trackSagaEventUseCase;

    public PaymentEventsConsumer(TrackSagaEventUseCase trackSagaEventUseCase) {
        this.trackSagaEventUseCase = trackSagaEventUseCase;
    }

    @KafkaListener(
            topics = "${kafka.topics.payment-authorized}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommerPaymentAuthorized(SagaEventMessageDto event) {
        traiter(event);
    }

    @KafkaListener(
            topics = "${kafka.topics.payment-failed}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommerPaymentFailed(SagaEventMessageDto event) {
        traiter(event);
    }

    private void traiter(SagaEventMessageDto event) {
        log.info("[CONSUMER] Événement paiement reçu - type={} orderId={}",
                event.getEventType(), event.getAggregateId());
        try {
            trackSagaEventUseCase.traiterEvenement(
                    UUID.fromString(event.getAggregateId()),
                    event.getEventType(),
                    event.getEventId(),
                    SERVICE_NAME,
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
