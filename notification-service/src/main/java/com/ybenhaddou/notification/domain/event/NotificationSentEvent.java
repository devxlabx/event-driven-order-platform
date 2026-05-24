package com.ybenhaddou.notification.domain.event;

import com.ybenhaddou.notification.domain.model.NotificationChannel;
import com.ybenhaddou.notification.domain.model.NotificationType;

import java.time.Instant;
import java.util.UUID;

/**
 * Événement publié après l'envoi réussi d'une notification.
 * <p>
 * Permet aux autres services de savoir qu'un client a bien été notifié.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public class NotificationSentEvent {

    /** Identifiant unique de l'événement */
    private String eventId;

    /** Type de l'événement */
    private String eventType;

    /** Identifiant de la commande concernée */
    private String aggregateId;

    /** Identifiant de la notification envoyée */
    private String notificationId;

    /** Canal utilisé */
    private NotificationChannel channel;

    /** Type de notification */
    private NotificationType notificationType;

    /** Date et heure d'occurrence */
    private Instant occurredAt;

    /** Identifiant de corrélation pour traçabilité */
    private String correlationId;

    public NotificationSentEvent() {
    }

    public NotificationSentEvent(String notificationId, String aggregateId,
                                  NotificationChannel channel, NotificationType notificationType,
                                  String correlationId) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = "NotificationSentEvent";
        this.notificationId = notificationId;
        this.aggregateId = aggregateId;
        this.channel = channel;
        this.notificationType = notificationType;
        this.occurredAt = Instant.now();
        this.correlationId = correlationId;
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

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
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
