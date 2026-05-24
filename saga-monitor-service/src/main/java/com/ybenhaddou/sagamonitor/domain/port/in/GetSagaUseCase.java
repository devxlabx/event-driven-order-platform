package com.ybenhaddou.sagamonitor.domain.port.in;

import com.ybenhaddou.sagamonitor.domain.model.SagaEvent;
import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port d'entrée pour la consultation des sagas.
 *
 * @author Yassim BEN HADDOU
 */
public interface GetSagaUseCase {

    /**
     * Récupère toutes les sagas, filtrable par statut.
     *
     * @param status filtre optionnel par statut (null = tous les statuts)
     * @return liste des états de saga
     */
    List<SagaState> obtenirToutesSagas(SagaStatus status);

    /**
     * Récupère l'état courant d'une saga.
     *
     * @param orderId identifiant de la commande
     * @return l'état de la saga si elle existe
     */
    Optional<SagaState> obtenirSaga(UUID orderId);

    /**
     * Récupère la chronologie complète des événements d'une saga.
     *
     * @param orderId identifiant de la commande
     * @return liste chronologique des événements
     */
    List<SagaEvent> obtenirTimeline(UUID orderId);
}
