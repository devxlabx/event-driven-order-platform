package com.ybenhaddou.sagamonitor.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Enregistrement d'un événement dans la chronologie d'une saga.
 * <p>
 * Permet de reconstituer la timeline complète d'une saga de commande.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public class SagaEvent {

    /** Identifiant unique de l'entrée de timeline */
    private UUID id;

    /** Identifiant de la commande associée */
    private UUID orderId;

    /** Type de l'événement (ex: OrderCreatedEvent) */
    private String eventType;

    /** Identifiant original de l'événement source */
    private String eventId;

    /** Date et heure d'occurrence de l'événement */
    private Instant occurredAt;

    /** Nom du service ayant émis l'événement */
    private String serviceName;

    /** Données brutes de l'événement en JSON */
    private String payload;

    public SagaEvent() {
    }

    /**
     * Crée un nouvel événement de saga.
     *
     * @param orderId     identifiant de la commande
     * @param eventType   type de l'événement
     * @param eventId     identifiant de l'événement source
     * @param serviceName service émetteur
     * @param payload     données de l'événement
     */
    public SagaEvent(UUID orderId, String eventType, String eventId,
                      String serviceName, String payload) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.eventType = eventType;
        this.eventId = eventId;
        this.occurredAt = Instant.now();
        this.serviceName = serviceName;
        this.payload = payload;
    }

    // ---- Getters et Setters ----

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }
}
