package com.ybenhaddou.notification.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Entité domaine représentant une notification envoyée à un client.
 * <p>
 * Correspond à un message envoyé suite à un événement de commande
 * (confirmation, annulation, etc.).
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public class Notification {

    /** Identifiant unique de la notification */
    private UUID id;

    /** Identifiant de la commande associée */
    private UUID orderId;

    /** Canal utilisé pour envoyer la notification */
    private NotificationChannel channel;

    /** Type de notification */
    private NotificationType type;

    /** Contenu JSON de la notification */
    private String payload;

    /** Statut actuel de la notification */
    private NotificationStatus status;

    /** Date et heure de création */
    private Instant createdAt;

    /**
     * Constructeur pour la création d'une nouvelle notification.
     *
     * @param orderId identifiant de la commande
     * @param channel canal de diffusion
     * @param type    type de notification
     * @param payload contenu de la notification en JSON
     * @param status  statut initial
     */
    public Notification(UUID orderId, NotificationChannel channel,
                        NotificationType type, String payload, NotificationStatus status) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.channel = channel;
        this.type = type;
        this.payload = payload;
        this.status = status;
        this.createdAt = Instant.now();
    }

    /** Constructeur par défaut requis par JPA / MapStruct */
    public Notification() {
    }

    // ---- Getters ----

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public NotificationType getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    // ---- Setters (pour reconstruction depuis persistance) ----

    public void setId(UUID id) {
        this.id = id;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", channel=" + channel +
                ", type=" + type +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}
