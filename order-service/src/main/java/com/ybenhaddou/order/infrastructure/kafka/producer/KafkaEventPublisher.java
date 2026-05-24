package com.ybenhaddou.order.infrastructure.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ybenhaddou.order.domain.port.out.EventPublisher;
import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Implémentation du port sortant {@link EventPublisher} via l'Outbox Pattern.
 * <p>
 * Persiste l'événement dans la table outbox_events (PENDING) dans la même
 * transaction que l'agrégat. Le scheduler {@link OutboxPublisherScheduler}
 * se charge de le publier sur Kafka.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class KafkaEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);

    private final JpaOutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public KafkaEventPublisher(JpaOutboxEventRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publierEvenement(UUID aggregateId, String eventType, String eventVersion, Object payload) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);

            OutboxEventEntity outboxEvent = new OutboxEventEntity();
            outboxEvent.setAggregateId(aggregateId);
            outboxEvent.setEventType(eventType);
            outboxEvent.setEventVersion(eventVersion);
            outboxEvent.setPayload(payloadJson);
            outboxEvent.setStatus(OutboxEventEntity.OutboxStatus.PENDING);

            outboxRepository.save(outboxEvent);
            log.debug("Événement enregistré dans l'outbox : type={}, aggregateId={}", eventType, aggregateId);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Impossible de sérialiser l'événement : " + eventType, e);
        }
    }
}
