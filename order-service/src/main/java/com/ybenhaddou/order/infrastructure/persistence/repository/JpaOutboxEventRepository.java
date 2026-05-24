package com.ybenhaddou.order.infrastructure.persistence.repository;

import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity;
import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity.OutboxStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Repository JPA pour les événements Outbox.
 *
 * @author Yassim BEN HADDOU
 */
public interface JpaOutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {

    /**
     * Récupère les événements en attente de publication, limités pour éviter la surcharge.
     * Utilise Pageable pour la limite afin de rester compatible avec toutes les bases de données.
     *
     * @param status   statut à filtrer
     * @param pageable paramètre de pagination (utiliser PageRequest.of(0, limite))
     * @return liste des événements à publier
     */
    @Query("SELECT o FROM OutboxEventEntity o WHERE o.status = :status ORDER BY o.createdAt ASC")
    List<OutboxEventEntity> trouverParStatut(@Param("status") OutboxStatus status, Pageable pageable);

    /**
     * Récupère l'historique des événements liés à un agrégat donné.
     *
     * @param aggregateId identifiant de l'agrégat
     * @return liste ordonnée par date de création
     */
    List<OutboxEventEntity> findByAggregateIdOrderByCreatedAtAsc(UUID aggregateId);
}
