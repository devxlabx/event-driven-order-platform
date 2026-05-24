package com.ybenhaddou.sagamonitor.infrastructure.persistence.adapter;

import com.ybenhaddou.sagamonitor.domain.model.SagaEvent;
import com.ybenhaddou.sagamonitor.domain.port.out.SagaEventRepositoryPort;
import com.ybenhaddou.sagamonitor.infrastructure.persistence.entity.SagaEventEntity;
import com.ybenhaddou.sagamonitor.infrastructure.persistence.repository.SagaEventJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Adaptateur de persistance PostgreSQL pour les événements de saga (timeline).
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class SagaEventPersistenceAdapter implements SagaEventRepositoryPort {

    private final SagaEventJpaRepository jpaRepository;

    public SagaEventPersistenceAdapter(SagaEventJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SagaEvent sauvegarder(SagaEvent sagaEvent) {
        SagaEventEntity entity = versEntite(sagaEvent);
        return versDomaine(jpaRepository.save(entity));
    }

    @Override
    public List<SagaEvent> trouverParOrderIdOrdreChronologique(UUID orderId) {
        return jpaRepository.findByOrderIdOrderByOccurredAtAsc(orderId)
                .stream()
                .map(this::versDomaine)
                .toList();
    }

    // ---- Mappings ----

    private SagaEventEntity versEntite(SagaEvent sagaEvent) {
        SagaEventEntity entity = new SagaEventEntity();
        entity.setId(sagaEvent.getId());
        entity.setOrderId(sagaEvent.getOrderId());
        entity.setEventType(sagaEvent.getEventType());
        entity.setEventId(sagaEvent.getEventId());
        entity.setOccurredAt(sagaEvent.getOccurredAt());
        entity.setServiceName(sagaEvent.getServiceName());
        entity.setPayload(sagaEvent.getPayload());
        return entity;
    }

    private SagaEvent versDomaine(SagaEventEntity entity) {
        SagaEvent sagaEvent = new SagaEvent();
        sagaEvent.setId(entity.getId());
        sagaEvent.setOrderId(entity.getOrderId());
        sagaEvent.setEventType(entity.getEventType());
        sagaEvent.setEventId(entity.getEventId());
        sagaEvent.setOccurredAt(entity.getOccurredAt());
        sagaEvent.setServiceName(entity.getServiceName());
        sagaEvent.setPayload(entity.getPayload());
        return sagaEvent;
    }
}
