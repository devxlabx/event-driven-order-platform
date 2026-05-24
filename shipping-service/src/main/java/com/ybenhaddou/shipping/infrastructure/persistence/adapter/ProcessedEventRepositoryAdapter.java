package com.ybenhaddou.shipping.infrastructure.persistence.adapter;

import com.ybenhaddou.shipping.domain.port.out.ProcessedEventRepository;
import com.ybenhaddou.shipping.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ybenhaddou.shipping.infrastructure.persistence.repository.JpaProcessedEventRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProcessedEventRepositoryAdapter implements ProcessedEventRepository {

    private final JpaProcessedEventRepository jpaRepository;

    public ProcessedEventRepositoryAdapter(JpaProcessedEventRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean existsById(UUID eventId) {
        return jpaRepository.existsById(eventId);
    }

    @Override
    public void save(UUID eventId, String eventType) {
        jpaRepository.save(new ProcessedEventEntity(eventId, eventType));
    }
}
