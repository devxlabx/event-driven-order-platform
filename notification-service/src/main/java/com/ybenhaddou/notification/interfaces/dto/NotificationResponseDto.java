package com.ybenhaddou.notification.interfaces.dto;

import com.ybenhaddou.notification.domain.model.NotificationChannel;
import com.ybenhaddou.notification.domain.model.NotificationStatus;
import com.ybenhaddou.notification.domain.model.NotificationType;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de réponse pour les notifications exposées via l'API REST.
 *
 * @author Yassim BEN HADDOU
 */
public record NotificationResponseDto(
        UUID id,
        UUID orderId,
        NotificationChannel channel,
        NotificationType type,
        String payload,
        NotificationStatus status,
        Instant createdAt
) {
}
