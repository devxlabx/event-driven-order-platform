package com.ybenhaddou.notification.infrastructure.kafka.consumer;

import com.ybenhaddou.notification.domain.model.NotificationType;
import com.ybenhaddou.notification.domain.port.in.SendNotificationUseCase;
import com.ybenhaddou.notification.domain.port.out.ProcessedEventRepositoryPort;
import com.ybenhaddou.notification.infrastructure.kafka.dto.OrderCancelledEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consumer Kafka pour l'événement d'annulation de commande.
 * <p>
 * Déclenche l'envoi d'une notification d'annulation au client.
 * Implémente l'idempotence via la table processed_events.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OrderCancelledEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCancelledEventConsumer.class);

    private final SendNotificationUseCase sendNotificationUseCase;
    private final ProcessedEventRepositoryPort processedEventRepository;

    public OrderCancelledEventConsumer(SendNotificationUseCase sendNotificationUseCase,
                                        ProcessedEventRepositoryPort processedEventRepository) {
        this.sendNotificationUseCase = sendNotificationUseCase;
        this.processedEventRepository = processedEventRepository;
    }

    /**
     * Consomme un OrderCancelledEvent et déclenche la notification d'annulation.
     *
     * @param event l'événement d'annulation de commande
     */
    @KafkaListener(
            topics = "${kafka.topics.order-cancelled}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommer(OrderCancelledEventDto event) {
        log.info("[CONSUMER] OrderCancelledEvent reçu - eventId={} orderId={}",
                event.getEventId(), event.getAggregateId());

        // Vérification d'idempotence
        if (processedEventRepository.estDejaTraite(event.getEventId())) {
            log.warn("[CONSUMER] Événement déjà traité, ignoré - eventId={}", event.getEventId());
            return;
        }

        try {
            UUID orderId = UUID.fromString(event.getAggregateId());
            String customerEmail = event.getCustomerEmail() != null
                    ? event.getCustomerEmail()
                    : "client@example.com";

            sendNotificationUseCase.envoyer(orderId, NotificationType.ORDER_CANCELLED,
                    customerEmail, event.getCorrelationId());

            // Marquage comme traité après succès
            processedEventRepository.marquerCommeTraite(event.getEventId(), event.getEventType());

            log.info("[CONSUMER] OrderCancelledEvent traité avec succès - orderId={}", orderId);

        } catch (Exception e) {
            log.error("[CONSUMER] Erreur lors du traitement de OrderCancelledEvent - eventId={} : {}",
                    event.getEventId(), e.getMessage(), e);
            throw e;
        }
    }
}
