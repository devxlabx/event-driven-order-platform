package com.ybenhaddou.notification.application.command;

import com.ybenhaddou.notification.domain.model.NotificationType;

import java.util.UUID;

/**
 * Commande encapsulant les données nécessaires pour envoyer une notification.
 *
 * @author Yassim BEN HADDOU
 */
public record EnvoyerNotificationCommand(
        UUID orderId,
        NotificationType type,
        String customerEmail,
        String correlationId
) {
}
