package com.ybenhaddou.sagamonitor.domain.port.in;

import com.ybenhaddou.sagamonitor.domain.model.SagaState;

import java.util.UUID;

/**
 * Port d'entrée pour le tracking des événements de saga.
 * <p>
 * Déclenché par chaque événement Kafka reçu pour mettre à jour l'état de la saga.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public interface TrackSagaEventUseCase {

    /**
     * Traite un événement et met à jour l'état de la saga correspondante.
     *
     * @param orderId     identifiant de la commande
     * @param eventType   type de l'événement
     * @param eventId     identifiant unique de l'événement
     * @param serviceName service émetteur de l'événement
     * @param payload     données brutes de l'événement en JSON
     * @return l'état mis à jour de la saga
     */
    SagaState traiterEvenement(UUID orderId, String eventType, String eventId,
                                String serviceName, String payload);
}
