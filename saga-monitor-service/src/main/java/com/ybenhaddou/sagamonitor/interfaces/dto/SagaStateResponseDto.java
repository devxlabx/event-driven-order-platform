package com.ybenhaddou.sagamonitor.interfaces.dto;

import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;
import com.ybenhaddou.sagamonitor.domain.model.SagaStep;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de réponse pour l'état d'une saga.
 *
 * @author Yassim BEN HADDOU
 */
public record SagaStateResponseDto(
        UUID orderId,
        SagaStep currentStep,
        SagaStatus status,
        String lastEventType,
        String failureReason,
        Instant startedAt,
        Instant completedAt
) {
}
