package com.ybenhaddou.notification.infrastructure.persistence.adapter;

import com.ybenhaddou.notification.domain.port.out.ProcessedEventRepositoryPort;
import com.ybenhaddou.notification.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ybenhaddou.notification.infrastructure.persistence.repository.ProcessedEventJpaRepository;
import org.springframework.stereotype.Component;

/**
 * Adaptateur de persistance pour la gestion de l'idempotence.
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class ProcessedEventPersistenceAdapter implements ProcessedEventRepositoryPort {

    private final ProcessedEventJpaRepository jpaRepository;

    public ProcessedEventPersistenceAdapter(ProcessedEventJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean estDejaTraite(String eventId) {
        return jpaRepository.existsById(eventId);
    }

    @Override
    public void marquerCommeTraite(String eventId, String eventType) {
        jpaRepository.save(new ProcessedEventEntity(eventId, eventType));
    }
}
