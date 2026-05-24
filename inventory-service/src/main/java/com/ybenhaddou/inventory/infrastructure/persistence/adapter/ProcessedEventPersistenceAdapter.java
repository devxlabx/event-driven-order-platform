package com.ybenhaddou.inventory.infrastructure.persistence.adapter;

import com.ybenhaddou.inventory.domain.port.out.ProcessedEventRepository;
import com.ybenhaddou.inventory.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ybenhaddou.inventory.infrastructure.persistence.repository.JpaProcessedEventRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Adaptateur de persistance implémentant le port sortant {@link ProcessedEventRepository}.
 * <p>
 * Gère la table {@code processed_events} pour garantir l'idempotence
 * des événements Kafka consommés.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class ProcessedEventPersistenceAdapter implements ProcessedEventRepository {

    private final JpaProcessedEventRepository jpaProcessedEventRepository;

    public ProcessedEventPersistenceAdapter(JpaProcessedEventRepository jpaProcessedEventRepository) {
        this.jpaProcessedEventRepository = jpaProcessedEventRepository;
    }

    @Override
    public boolean existeDejaTraite(UUID eventId) {
        return jpaProcessedEventRepository.existsById(eventId);
    }

    @Override
    public void marquerCommeTraite(UUID eventId, String eventType) {
        ProcessedEventEntity entity = new ProcessedEventEntity();
        entity.setEventId(eventId);
        entity.setEventType(eventType);
        entity.setProcessedAt(Instant.now());
        jpaProcessedEventRepository.save(entity);
    }
}
