package com.ybenhaddou.inventory.infrastructure.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ybenhaddou.inventory.domain.model.InventoryItem;
import com.ybenhaddou.inventory.domain.port.out.InventoryRepository;
import com.ybenhaddou.inventory.domain.port.out.ProcessedEventRepository;
import com.ybenhaddou.inventory.infrastructure.redis.InventoryRedisCache;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Consommateur Kafka pour les événements de paiement échoué et d'annulation de commande.
 * <p>
 * Libère le stock réservé lorsqu'une commande est annulée (compensation saga).
 * Traite à la fois {@code PaymentFailedEvent} et {@code OrderCancelledEvent}.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class PaymentFailedEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentFailedEventConsumer.class);

    private final InventoryRepository inventoryRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final InventoryRedisCache inventoryRedisCache;
    private final ObjectMapper objectMapper;

    public PaymentFailedEventConsumer(InventoryRepository inventoryRepository,
                                      ProcessedEventRepository processedEventRepository,
                                      InventoryRedisCache inventoryRedisCache,
                                      ObjectMapper objectMapper) {
        this.inventoryRepository = inventoryRepository;
        this.processedEventRepository = processedEventRepository;
        this.inventoryRedisCache = inventoryRedisCache;
        this.objectMapper = objectMapper;
    }

    /**
     * Écoute le topic des paiements échoués et libère le stock réservé.
     *
     * @param record enregistrement Kafka contenant l'événement sérialisé en JSON
     */
    @KafkaListener(
            topics = "${kafka.topics.payment-failed}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consommerPaymentFailedEvent(ConsumerRecord<String, String> record) {
        log.info("Événement PaymentFailedEvent reçu : partition={}, offset={}",
                record.partition(), record.offset());
        libererStockDepuisEvenement(record.value(), "PaymentFailedEvent");
    }

    /**
     * Écoute le topic des commandes annulées et libère le stock réservé.
     *
     * @param record enregistrement Kafka contenant l'événement sérialisé en JSON
     */
    @KafkaListener(
            topics = "${kafka.topics.order-cancelled}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consommerOrderCancelledEvent(ConsumerRecord<String, String> record) {
        log.info("Événement OrderCancelledEvent reçu : partition={}, offset={}",
                record.partition(), record.offset());
        libererStockDepuisEvenement(record.value(), "OrderCancelledEvent");
    }

    /**
     * Logique commune de libération de stock pour les événements d'annulation.
     *
     * @param rawPayload  payload JSON brut de l'événement
     * @param eventType   type de l'événement (pour journalisation et idempotence)
     */
    private void libererStockDepuisEvenement(String rawPayload, String eventType) {
        try {
            Map<?, ?> enveloppe = objectMapper.readValue(rawPayload, Map.class);

            UUID eventId = UUID.fromString((String) enveloppe.get("eventId"));

            // Idempotence : ignorer si déjà traité
            if (processedEventRepository.existeDejaTraite(eventId)) {
                log.warn("Événement {} déjà traité, ignoré : eventId={}", eventType, eventId);
                return;
            }

            Map<?, ?> payload = (Map<?, ?>) enveloppe.get("payload");
            UUID orderId = UUID.fromString((String) payload.get("orderId"));

            // Récupérer les articles de la commande depuis le payload
            List<?> rawItems = (List<?>) payload.get("items");
            if (rawItems == null || rawItems.isEmpty()) {
                log.warn("Aucun article trouvé dans l'événement {} pour orderId={}", eventType, orderId);
                processedEventRepository.marquerCommeTraite(eventId, eventType);
                return;
            }

            // Construire la map productId → quantité à libérer
            Map<String, Integer> itemsALiberer = new java.util.HashMap<>();
            for (Object rawItem : rawItems) {
                Map<?, ?> itemMap = (Map<?, ?>) rawItem;
                String productId = (String) itemMap.get("productId");
                int quantite = ((Number) itemMap.get("quantity")).intValue();
                itemsALiberer.put(productId, quantite);
            }

            // Charger et libérer le stock pour chaque produit
            List<InventoryItem> itemsEnStock = inventoryRepository
                    .trouverParProductIds(List.copyOf(itemsALiberer.keySet()));

            List<InventoryItem> itemsMisAJour = itemsEnStock.stream()
                    .map(item -> {
                        Integer quantiteALiberer = itemsALiberer.get(item.getProductId());
                        if (quantiteALiberer != null && quantiteALiberer > 0) {
                            item.libererStock(quantiteALiberer);
                        }
                        return item;
                    })
                    .toList();

            inventoryRepository.sauvegarderTous(itemsMisAJour);

            // Invalider le cache Redis pour les produits modifiés
            itemsALiberer.keySet().forEach(inventoryRedisCache::invaliderCache);

            // Marquer l'événement comme traité
            processedEventRepository.marquerCommeTraite(eventId, eventType);

            log.info("Stock libéré avec succès pour orderId={} ({})", orderId, eventType);

        } catch (Exception e) {
            log.error("Erreur lors du traitement de l'événement {} : {}", eventType, e.getMessage(), e);
            throw new RuntimeException("Échec de la libération du stock pour l'événement " + eventType, e);
        }
    }
}
