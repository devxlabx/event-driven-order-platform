package com.ybenhaddou.notification.infrastructure.kafka.consumer;

import com.ybenhaddou.notification.domain.model.NotificationType;
import com.ybenhaddou.notification.domain.port.in.SendNotificationUseCase;
import com.ybenhaddou.notification.domain.port.out.ProcessedEventRepositoryPort;
import com.ybenhaddou.notification.infrastructure.kafka.dto.OrderConfirmedEventDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consumer Kafka pour l'événement de confirmation de commande.
 * <p>
 * Déclenche l'envoi d'une notification de confirmation au client.
 * Implémente l'idempotence via la table processed_events.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OrderConfirmedEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConfirmedEventConsumer.class);

    private final SendNotificationUseCase sendNotificationUseCase;
    private final ProcessedEventRepositoryPort processedEventRepository;

    public OrderConfirmedEventConsumer(SendNotificationUseCase sendNotificationUseCase,
                                        ProcessedEventRepositoryPort processedEventRepository) {
        this.sendNotificationUseCase = sendNotificationUseCase;
        this.processedEventRepository = processedEventRepository;
    }

    /**
     * Consomme un OrderConfirmedEvent et déclenche la notification de confirmation.
     *
     * @param event l'événement de confirmation de commande
     */
    @KafkaListener(
            topics = "${kafka.topics.order-confirmed}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommer(OrderConfirmedEventDto event) {
        log.info("[CONSUMER] OrderConfirmedEvent reçu - eventId={} orderId={}",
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

            sendNotificationUseCase.envoyer(orderId, NotificationType.ORDER_CONFIRMED,
                    customerEmail, event.getCorrelationId());

            // Marquage comme traité après succès
            processedEventRepository.marquerCommeTraite(event.getEventId(), event.getEventType());

            log.info("[CONSUMER] OrderConfirmedEvent traité avec succès - orderId={}", orderId);

        } catch (Exception e) {
            log.error("[CONSUMER] Erreur lors du traitement de OrderConfirmedEvent - eventId={} : {}",
                    event.getEventId(), e.getMessage(), e);
            throw e; // Re-throw pour déclenchement retry Kafka
        }
    }
}
