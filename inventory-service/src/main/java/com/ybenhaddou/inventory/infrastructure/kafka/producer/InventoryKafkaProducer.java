package com.ybenhaddou.inventory.infrastructure.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ybenhaddou.inventory.domain.port.out.EventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Producteur Kafka implémentant le port sortant {@link EventPublisher}.
 * <p>
 * Publie les événements de stock (StockReservedEvent, StockReservationFailedEvent)
 * vers les topics Kafka configurés.
 * L'enveloppe inclut : eventId, eventType, eventVersion, occurredOn, payload.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class InventoryKafkaProducer implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(InventoryKafkaProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.stock-reserved}")
    private String topicStockReserved;

    @Value("${kafka.topics.stock-reservation-failed}")
    private String topicStockReservationFailed;

    public InventoryKafkaProducer(KafkaTemplate<String, String> kafkaTemplate,
                                  ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publierEvenement(UUID aggregateId, String eventType, String eventVersion, Object payload) {
        // Construction de l'enveloppe standardisée de l'événement
        Map<String, Object> enveloppe = new HashMap<>();
        enveloppe.put("eventId", UUID.randomUUID().toString());
        enveloppe.put("eventType", eventType);
        enveloppe.put("eventVersion", eventVersion);
        enveloppe.put("aggregateId", aggregateId.toString());
        enveloppe.put("occurredOn", Instant.now().toString());
        enveloppe.put("payload", payload);

        String topic = determinerTopic(eventType);

        try {
            String messageJson = objectMapper.writeValueAsString(enveloppe);
            kafkaTemplate.send(topic, aggregateId.toString(), messageJson)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Échec de la publication de l'événement {} vers le topic '{}' : {}",
                                    eventType, topic, ex.getMessage());
                        } else {
                            log.info("Événement {} publié avec succès : topic={}, partition={}, offset={}",
                                    eventType, topic,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Erreur lors de la sérialisation de l'événement {} : {}", eventType, e.getMessage(), e);
            throw new RuntimeException("Échec de la publication de l'événement " + eventType, e);
        }
    }

    /**
     * Détermine le topic Kafka cible en fonction du type d'événement.
     *
     * @param eventType type de l'événement
     * @return nom du topic Kafka
     */
    private String determinerTopic(String eventType) {
        return switch (eventType) {
            case "StockReservedEvent" -> topicStockReserved;
            case "StockReservationFailedEvent" -> topicStockReservationFailed;
            default -> {
                log.warn("Type d'événement inconnu pour le routage : {}", eventType);
                yield topicStockReserved;
            }
        };
    }
}
