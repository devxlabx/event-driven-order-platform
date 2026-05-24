package com.ybenhaddou.sagamonitor.infrastructure.persistence.repository;

import com.ybenhaddou.sagamonitor.infrastructure.persistence.entity.ProcessedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository Spring Data JPA pour la table d'idempotence.
 *
 * @author Yassim BEN HADDOU
 */
@Repository
public interface ProcessedEventJpaRepository extends JpaRepository<ProcessedEventEntity, String> {
}
