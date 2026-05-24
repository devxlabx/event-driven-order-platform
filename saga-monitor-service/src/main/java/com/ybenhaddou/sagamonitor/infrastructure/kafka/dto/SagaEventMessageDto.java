package com.ybenhaddou.sagamonitor.infrastructure.kafka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

/**
 * DTO générique pour la réception de tous les événements de saga depuis Kafka.
 * <p>
 * Les champs communs eventId, eventType, aggregateId, occurredAt et correlationId
 * sont extraits de chaque événement pour alimenter la timeline.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SagaEventMessageDto {

    /** Identifiant unique de l'événement */
    private String eventId;

    /** Type de l'événement (ex: OrderCreatedEvent) */
    private String eventType;

    /** Identifiant de la commande */
    private String aggregateId;

    /** Date et heure d'occurrence */
    private Instant occurredAt;

    /** Identifiant de corrélation */
    private String correlationId;

    /** Raison d'échec (pour les événements de type failed/cancelled) */
    private String reason;

    public SagaEventMessageDto() {
    }

    // ---- Getters et Setters ----

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public void setAggregateId(String aggregateId) {
        this.aggregateId = aggregateId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
