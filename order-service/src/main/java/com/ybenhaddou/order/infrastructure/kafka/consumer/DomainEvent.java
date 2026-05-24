package com.ybenhaddou.order.infrastructure.kafka.consumer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

/**
 * Enveloppe commune pour tous les événements de domaine transportés via Kafka.
 * <p>
 * Contient les métadonnées de traçabilité (corrélation, causalité) en plus
 * du payload métier sérialisé.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DomainEvent(
        UUID eventId,
        String eventType,
        String eventVersion,
        UUID aggregateId,
        Instant occurredAt,
        UUID correlationId,
        UUID causationId,
        Object payload
) {}
