package com.ybenhaddou.sagamonitor.interfaces.mapper;

import com.ybenhaddou.sagamonitor.domain.model.SagaEvent;
import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.interfaces.dto.SagaEventResponseDto;
import com.ybenhaddou.sagamonitor.interfaces.dto.SagaStateResponseDto;
import org.springframework.stereotype.Component;

/**
 * Mapper entre les modèles domaine de saga et les DTOs de réponse REST.
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class SagaDtoMapper {

    /**
     * Convertit un état de saga en DTO de réponse.
     *
     * @param sagaState l'état de la saga
     * @return le DTO de réponse
     */
    public SagaStateResponseDto versSagaStateDto(SagaState sagaState) {
        return new SagaStateResponseDto(
                sagaState.getOrderId(),
                sagaState.getCurrentStep(),
                sagaState.getStatus(),
                sagaState.getLastEventType(),
                sagaState.getFailureReason(),
                sagaState.getStartedAt(),
                sagaState.getCompletedAt()
        );
    }

    /**
     * Convertit un événement de saga en DTO de réponse.
     *
     * @param sagaEvent l'événement de saga
     * @return le DTO de réponse
     */
    public SagaEventResponseDto versSagaEventDto(SagaEvent sagaEvent) {
        return new SagaEventResponseDto(
                sagaEvent.getId(),
                sagaEvent.getOrderId(),
                sagaEvent.getEventType(),
                sagaEvent.getEventId(),
                sagaEvent.getOccurredAt(),
                sagaEvent.getServiceName(),
                sagaEvent.getPayload()
        );
    }
}
