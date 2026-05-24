package com.ybenhaddou.notification.infrastructure.kafka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

/**
 * DTO représentant l'événement OrderConfirmedEvent reçu depuis Kafka.
 *
 * @author Yassim BEN HADDOU
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderConfirmedEventDto {

    /** Identifiant unique de l'événement */
    private String eventId;

    /** Type de l'événement */
    private String eventType;

    /** Identifiant de la commande (aggregateId) */
    private String aggregateId;

    /** Email du client */
    private String customerEmail;

    /** Montant total de la commande */
    private Double totalAmount;

    /** Date et heure d'occurrence */
    private Instant occurredAt;

    /** Identifiant de corrélation */
    private String correlationId;

    public OrderConfirmedEventDto() {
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

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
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
