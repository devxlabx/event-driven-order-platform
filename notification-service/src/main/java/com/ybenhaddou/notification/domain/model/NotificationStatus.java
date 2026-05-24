package com.ybenhaddou.notification.domain.model;

/**
 * Statut d'une notification dans son cycle de vie.
 *
 * @author Yassim BEN HADDOU
 */
public enum NotificationStatus {

    /** La notification est en attente d'envoi */
    PENDING,

    /** La notification a été envoyée avec succès */
    SENT,

    /** L'envoi de la notification a échoué */
    FAILED
}
