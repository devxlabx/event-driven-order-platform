package com.ybenhaddou.sagamonitor.application.query;

import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;

import java.util.UUID;

/**
 * Requête pour la consultation d'une saga.
 *
 * @author Yassim BEN HADDOU
 */
public record GetSagaQuery(
        UUID orderId,
        SagaStatus statusFiltre
) {
}
