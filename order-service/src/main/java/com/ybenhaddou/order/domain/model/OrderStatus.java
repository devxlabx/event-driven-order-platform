package com.ybenhaddou.order.domain.model;

/**
 * Statuts possibles d'une commande tout au long de son cycle de vie.
 *
 * @author Yassim BEN HADDOU
 */
public enum OrderStatus {

    /** Commande créée, en attente de traitement */
    CREATED,

    /** Stock réservé avec succès */
    STOCK_RESERVED,

    /** Réservation de stock refusée */
    STOCK_REJECTED,

    /** Paiement autorisé avec succès */
    PAYMENT_AUTHORIZED,

    /** Paiement échoué */
    PAYMENT_FAILED,

    /** Expédition créée avec succès */
    SHIPPING_CREATED,

    /** Commande confirmée (saga complète avec succès) */
    CONFIRMED,

    /** Commande annulée (échec dans la saga) */
    CANCELLED
}
