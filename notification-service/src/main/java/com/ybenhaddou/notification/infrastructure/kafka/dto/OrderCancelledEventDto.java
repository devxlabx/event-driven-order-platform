package com.ybenhaddou.notification.infrastructure.kafka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

/**
 * DTO représentant l'événement OrderCancelledEvent reçu depuis Kafka.
 *
 * @author Yassim BEN HADDOU
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderCancelledEventDto {

    /** Identifiant unique de l'événement */
    private String eventId;

    /** Type de l'événement */
    private String eventType;

    /** Identifiant de la commande (aggregateId) */
    private String aggregateId;

    /** Email du client */
    private String customerEmail;

    /** Raison de l'annulation */
    private String reason;

    /** Date et heure d'occurrence */
    private Instant occurredAt;

    /** Identifiant de corrélation */
    private String correlationId;

    public OrderCancelledEventDto() {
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

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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
}
