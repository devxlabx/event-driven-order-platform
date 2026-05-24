package com.ybenhaddou.sagamonitor.domain.model;

/**
 * Étapes successives d'une saga de commande.
 * <p>
 * Reflète la progression de la commande à travers les différents services
 * de la plateforme event-driven.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public enum SagaStep {

    /** Commande créée — étape initiale */
    ORDER_CREATED,

    /** Stock réservé par le service inventaire */
    STOCK_RESERVED,

    /** Paiement autorisé par le service paiement */
    PAYMENT_AUTHORIZED,

    /** Expédition créée par le service livraison */
    SHIPPING_CREATED,

    /** Commande confirmée — étape finale succès */
    CONFIRMED,

    /** Échec de la réservation de stock */
    STOCK_RESERVATION_FAILED,

    /** Échec du paiement */
    PAYMENT_FAILED
}
