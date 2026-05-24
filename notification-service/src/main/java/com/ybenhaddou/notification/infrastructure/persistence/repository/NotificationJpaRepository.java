package com.ybenhaddou.notification.infrastructure.persistence.repository;

import com.ybenhaddou.notification.infrastructure.persistence.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository Spring Data JPA pour les notifications.
 *
 * @author Yassim BEN HADDOU
 */
@Repository
public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, UUID> {

    /**
     * Récupère toutes les notifications d'une commande.
     *
     * @param orderId identifiant de la commande
     * @return liste des notifications
     */
    List<NotificationEntity> findByOrderIdOrderByCreatedAtDesc(UUID orderId);
}
