package com.ybenhaddou.sagamonitor.infrastructure.persistence.adapter;

import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;
import com.ybenhaddou.sagamonitor.domain.port.out.SagaStateRepositoryPort;
import com.ybenhaddou.sagamonitor.infrastructure.persistence.entity.SagaStateEntity;
import com.ybenhaddou.sagamonitor.infrastructure.persistence.repository.SagaStateJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptateur de persistance PostgreSQL pour les états de saga.
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class SagaStatePersistenceAdapter implements SagaStateRepositoryPort {

    private final SagaStateJpaRepository jpaRepository;

    public SagaStatePersistenceAdapter(SagaStateJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SagaState sauvegarder(SagaState sagaState) {
        SagaStateEntity entity = versEntite(sagaState);
        // Charger la version existante pour éviter les conflits d'optimistic locking
        jpaRepository.findById(sagaState.getOrderId())
                .ifPresent(existante -> entity.setVersion(existante.getVersion()));
        return versDomaine(jpaRepository.save(entity));
    }

    @Override
    public Optional<SagaState> trouverParOrderId(UUID orderId) {
        return jpaRepository.findById(orderId).map(this::versDomaine);
    }

    @Override
    public List<SagaState> trouverTout(SagaStatus status) {
        if (status == null) {
            return jpaRepository.findAll().stream().map(this::versDomaine).toList();
        }
        return jpaRepository.findByStatus(status).stream().map(this::versDomaine).toList();
    }

    // ---- Mappings ----

    private SagaStateEntity versEntite(SagaState saga) {
        SagaStateEntity entity = new SagaStateEntity();
        entity.setOrderId(saga.getOrderId());
        entity.setCurrentStep(saga.getCurrentStep());
        entity.setStatus(saga.getStatus());
        entity.setLastEventType(saga.getLastEventType());
        entity.setFailureReason(saga.getFailureReason());
        entity.setStartedAt(saga.getStartedAt());
        entity.setCompletedAt(saga.getCompletedAt());
        return entity;
    }

    private SagaState versDomaine(SagaStateEntity entity) {
        SagaState saga = new SagaState();
        saga.setOrderId(entity.getOrderId());
        saga.setCurrentStep(entity.getCurrentStep());
        saga.setStatus(entity.getStatus());
        saga.setLastEventType(entity.getLastEventType());
        saga.setFailureReason(entity.getFailureReason());
        saga.setStartedAt(entity.getStartedAt());
        saga.setCompletedAt(entity.getCompletedAt());
        return saga;
    }
}
