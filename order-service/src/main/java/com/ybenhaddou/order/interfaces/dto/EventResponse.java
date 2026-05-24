package com.ybenhaddou.order.interfaces.dto;

import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity.OutboxStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de réponse représentant un événement de l'historique d'une commande.
 *
 * @author Yassim BEN HADDOU
 */
public record EventResponse(
        UUID id,
        String eventType,
        String eventVersion,
        OutboxStatus status,
        Instant createdAt,
        Instant publishedAt,
        int retryCount
) {}
