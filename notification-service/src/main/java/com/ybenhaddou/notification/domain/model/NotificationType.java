package com.ybenhaddou.notification.domain.model;

/**
 * Type de notification envoyée au client.
 *
 * @author Yassim BEN HADDOU
 */
public enum NotificationType {

    /** Confirmation de commande */
    ORDER_CONFIRMED,

    /** Annulation de commande */
    ORDER_CANCELLED,

    /** Échec du paiement */
    PAYMENT_FAILED
}
