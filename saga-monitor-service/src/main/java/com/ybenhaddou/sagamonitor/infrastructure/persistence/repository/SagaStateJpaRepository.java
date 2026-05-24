package com.ybenhaddou.sagamonitor.infrastructure.persistence.repository;

import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;
import com.ybenhaddou.sagamonitor.infrastructure.persistence.entity.SagaStateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository Spring Data JPA pour les états de saga.
 *
 * @author Yassim BEN HADDOU
 */
@Repository
public interface SagaStateJpaRepository extends JpaRepository<SagaStateEntity, UUID> {

    /**
     * Filtre les sagas par statut.
     *
     * @param status statut de filtrage
     * @return liste des sagas correspondantes
     */
    List<SagaStateEntity> findByStatus(SagaStatus status);
}
