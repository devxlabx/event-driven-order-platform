package com.ybenhaddou.payment.infrastructure.persistence.adapter;

import com.ybenhaddou.payment.domain.port.out.ProcessedEventRepository;
import com.ybenhaddou.payment.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ybenhaddou.payment.infrastructure.persistence.repository.JpaProcessedEventRepository;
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
