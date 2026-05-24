package com.ybenhaddou.sagamonitor.domain.model;

/**
 * Statut global d'une saga de commande.
 *
 * @author Yassim BEN HADDOU
 */
public enum SagaStatus {

    /** La saga est en cours de traitement */
    IN_PROGRESS,

    /** La saga s'est terminée avec succès */
    COMPLETED,

    /** La saga a échoué et une compensation a été déclenchée */
    FAILED
}
