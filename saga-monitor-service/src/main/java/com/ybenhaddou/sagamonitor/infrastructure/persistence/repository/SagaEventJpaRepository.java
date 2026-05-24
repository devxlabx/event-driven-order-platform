package com.ybenhaddou.sagamonitor.infrastructure.persistence.repository;

import com.ybenhaddou.sagamonitor.infrastructure.persistence.entity.SagaEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository Spring Data JPA pour les événements de saga (timeline).
 *
 * @author Yassim BEN HADDOU
 */
@Repository
public interface SagaEventJpaRepository extends JpaRepository<SagaEventEntity, UUID> {

    /**
     * Récupère les événements d'une saga dans l'ordre chronologique.
     *
     * @param orderId identifiant de la commande
     * @return liste chronologique des événements
     */
    List<SagaEventEntity> findByOrderIdOrderByOccurredAtAsc(UUID orderId);
}
