package com.ybenhaddou.notification.domain.service;

import com.ybenhaddou.notification.domain.model.Notification;
import com.ybenhaddou.notification.domain.model.NotificationChannel;
import com.ybenhaddou.notification.domain.model.NotificationStatus;
import com.ybenhaddou.notification.domain.model.NotificationType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service domaine responsable de la logique métier des notifications.
 * <p>
 * Simule l'envoi de notifications via des logs structurés
 * en attendant l'intégration avec un fournisseur réel (SendGrid, Twilio, etc.).
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class NotificationDomainService {

    private static final Logger log = LoggerFactory.getLogger(NotificationDomainService.class);

    /**
     * Simule l'envoi d'une notification email pour une commande donnée.
     *
     * @param orderId       identifiant de la commande
     * @param type          type de notification
     * @param customerEmail adresse email du client
     * @return la notification créée avec le statut SENT
     */
    public Notification envoyerNotification(UUID orderId, NotificationType type, String customerEmail) {
        // Simulation de l'envoi — dans un cas réel, appel à un fournisseur SMTP/SMS
        log.info("[NOTIFICATION] Envoi notification {} pour commande {} à {}",
                type, orderId, customerEmail);

        String payload = construirePayload(type, orderId, customerEmail);

        // Log structuré simulant la réponse du fournisseur
        log.info("[NOTIFICATION] Notification {} envoyée avec succès via EMAIL - orderId={} destinataire={}",
                type, orderId, customerEmail);

        return new Notification(orderId, NotificationChannel.EMAIL, type, payload, NotificationStatus.SENT);
    }

    /**
     * Construit le payload JSON de la notification.
     *
     * @param type    type de notification
     * @param orderId identifiant de la commande
     * @param email   email du destinataire
     * @return payload JSON sous forme de chaîne
     */
    private String construirePayload(NotificationType type, UUID orderId, String email) {
        return switch (type) {
            case ORDER_CONFIRMED -> String.format(
                    "{\"sujet\":\"Votre commande %s a été confirmée\",\"destinataire\":\"%s\",\"message\":\"Votre commande est confirmée et en cours de traitement.\"}",
                    orderId, email
            );
            case ORDER_CANCELLED -> String.format(
                    "{\"sujet\":\"Votre commande %s a été annulée\",\"destinataire\":\"%s\",\"message\":\"Votre commande a été annulée. Un remboursement sera effectué si nécessaire.\"}",
                    orderId, email
            );
            case PAYMENT_FAILED -> String.format(
                    "{\"sujet\":\"Échec du paiement pour la commande %s\",\"destinataire\":\"%s\",\"message\":\"Le paiement de votre commande a échoué. Veuillez mettre à jour vos informations de paiement.\"}",
                    orderId, email
            );
        };
    }
}
