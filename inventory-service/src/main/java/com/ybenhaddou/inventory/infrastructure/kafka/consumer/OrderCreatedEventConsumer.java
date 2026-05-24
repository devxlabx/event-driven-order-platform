package com.ybenhaddou.inventory.infrastructure.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ybenhaddou.inventory.application.command.ReserveStockCommand;
import com.ybenhaddou.inventory.domain.port.in.ReserveStockUseCase;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Consommateur Kafka pour l'événement {@code OrderCreatedEvent}.
 * <p>
 * Déclenche la réservation de stock à la création d'une commande.
 * L'idempotence est garantie par la table {@code processed_events}.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OrderCreatedEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedEventConsumer.class);

    private final ReserveStockUseCase reserveStockUseCase;
    private final ObjectMapper objectMapper;

    public OrderCreatedEventConsumer(ReserveStockUseCase reserveStockUseCase,
                                     ObjectMapper objectMapper) {
        this.reserveStockUseCase = reserveStockUseCase;
        this.objectMapper = objectMapper;
    }

    /**
     * Écoute le topic des commandes créées et déclenche la réservation de stock.
     *
     * @param record enregistrement Kafka contenant l'événement sérialisé en JSON
     */
    @KafkaListener(
            topics = "${kafka.topics.order-created}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consommerOrderCreatedEvent(ConsumerRecord<String, String> record) {
        log.info("Événement OrderCreatedEvent reçu : partition={}, offset={}",
                record.partition(), record.offset());

        try {
            // Désérialisation de l'enveloppe de l'événement
            Map<?, ?> enveloppe = objectMapper.readValue(record.value(), Map.class);

            UUID eventId = UUID.fromString((String) enveloppe.get("eventId"));
            Map<?, ?> payload = (Map<?, ?>) enveloppe.get("payload");

            UUID orderId = UUID.fromString((String) payload.get("orderId"));
            UUID customerId = UUID.fromString((String) payload.get("customerId"));

            // Mapping des articles de la commande
            List<?> rawItems = (List<?>) payload.get("items");
            List<ReserveStockCommand.ArticleCommande> articles = rawItems.stream()
                    .map(rawItem -> {
                        Map<?, ?> itemMap = (Map<?, ?>) rawItem;
                        String productId = (String) itemMap.get("productId");
                        int quantite = ((Number) itemMap.get("quantity")).intValue();
                        return new ReserveStockCommand.ArticleCommande(productId, quantite);
                    })
                    .toList();

            ReserveStockCommand command = new ReserveStockCommand(eventId, orderId, customerId, articles);
            reserveStockUseCase.reserverStock(command);

        } catch (Exception e) {
            log.error("Erreur lors du traitement de l'événement OrderCreatedEvent : {}", e.getMessage(), e);
            // En cas d'erreur de désérialisation, on logue sans rejeter (Dead Letter Queue à configurer)
            throw new RuntimeException("Échec du traitement de l'événement OrderCreatedEvent", e);
        }
    }
}
