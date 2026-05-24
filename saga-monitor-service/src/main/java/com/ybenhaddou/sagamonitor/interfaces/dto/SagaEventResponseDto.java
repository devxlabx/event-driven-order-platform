package com.ybenhaddou.sagamonitor.interfaces.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de réponse pour un événement de la timeline d'une saga.
 *
 * @author Yassim BEN HADDOU
 */
public record SagaEventResponseDto(
        UUID id,
        UUID orderId,
        String eventType,
        String eventId,
        Instant occurredAt,
        String serviceName,
        String payload
) {
}
