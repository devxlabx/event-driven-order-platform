package com.ybenhaddou.inventory.infrastructure.persistence.repository;

import com.ybenhaddou.inventory.infrastructure.persistence.entity.ProcessedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repository JPA pour la table des événements traités (idempotence).
 *
 * @author Yassim BEN HADDOU
 */
public interface JpaProcessedEventRepository extends JpaRepository<ProcessedEventEntity, UUID> {
}
