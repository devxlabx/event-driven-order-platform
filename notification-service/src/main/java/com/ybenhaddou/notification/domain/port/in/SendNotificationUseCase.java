package com.ybenhaddou.notification.domain.port.in;

import com.ybenhaddou.notification.domain.model.Notification;
import com.ybenhaddou.notification.domain.model.NotificationType;

import java.util.UUID;

/**
 * Port d'entrée (use case) pour l'envoi d'une notification.
 * <p>
 * Définit le contrat de l'application pour déclencher une notification
 * suite à un événement de commande.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public interface SendNotificationUseCase {

    /**
     * Envoie une notification pour une commande donnée.
     *
     * @param orderId       identifiant de la commande
     * @param type          type de notification à envoyer
     * @param customerEmail adresse email du client destinataire
     * @param correlationId identifiant de corrélation de l'événement source
     * @return la notification créée et persistée
     */
    Notification envoyer(UUID orderId, NotificationType type, String customerEmail, String correlationId);
}
