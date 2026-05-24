package com.ybenhaddou.order.infrastructure.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.model.OrderStatus;
import com.ybenhaddou.order.domain.port.out.EventPublisher;
import com.ybenhaddou.order.domain.port.out.OrderRepository;
import com.ybenhaddou.order.domain.service.OrderDomainService;
import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity;
import com.ybenhaddou.order.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaOutboxEventRepository;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaProcessedEventRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/**
 * Consommateur des événements externes qui impactent le statut d'une commande.
 * <p>
 * Implémente l'idempotence via la table processed_events : chaque événement
 * est identifié par son eventId unique et ne sera traité qu'une seule fois.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;
    private final EventPublisher eventPublisher;
    private final JpaProcessedEventRepository processedEventRepository;
    private final JpaOutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderEventConsumer(OrderRepository orderRepository,
                               OrderDomainService orderDomainService,
                               EventPublisher eventPublisher,
                               JpaProcessedEventRepository processedEventRepository,
                               JpaOutboxEventRepository outboxEventRepository,
                               ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.orderDomainService = orderDomainService;
        this.eventPublisher = eventPublisher;
        this.processedEventRepository = processedEventRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "inventory.stock.reserved", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onStockReserved(ConsumerRecord<String, String> record) {
        traiterEvenement(record, "StockReservedEvent", (orderId, payload) -> {
            Order order = trouverCommande(orderId);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.STOCK_RESERVED);
            orderRepository.sauvegarder(order);
            log.info("Stock réservé → statut mis à jour : orderId={}", orderId);
        });
    }

    @KafkaListener(topics = "inventory.stock.reservation.failed", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onStockReservationFailed(ConsumerRecord<String, String> record) {
        traiterEvenement(record, "StockReservationFailedEvent", (orderId, payload) -> {
            Order order = trouverCommande(orderId);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.STOCK_REJECTED);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.CANCELLED);
            orderRepository.sauvegarder(order);

            // Publication de l'annulation dans l'outbox
            publierEvenementsAggregat(order);
            log.warn("Réservation de stock échouée → commande annulée : orderId={}", orderId);
        });
    }

    @KafkaListener(topics = "payment.authorized", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onPaymentAuthorized(ConsumerRecord<String, String> record) {
        traiterEvenement(record, "PaymentAuthorizedEvent", (orderId, payload) -> {
            Order order = trouverCommande(orderId);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.PAYMENT_AUTHORIZED);
            orderRepository.sauvegarder(order);
            log.info("Paiement autorisé → statut mis à jour : orderId={}", orderId);
        });
    }

    @KafkaListener(topics = "payment.failed", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onPaymentFailed(ConsumerRecord<String, String> record) {
        traiterEvenement(record, "PaymentFailedEvent", (orderId, payload) -> {
            Order order = trouverCommande(orderId);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.PAYMENT_FAILED);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.CANCELLED);
            orderRepository.sauvegarder(order);

            publierEvenementsAggregat(order);
            log.warn("Paiement échoué → commande annulée : orderId={}", orderId);
        });
    }

    @KafkaListener(topics = "shipping.created", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onShippingCreated(ConsumerRecord<String, String> record) {
        traiterEvenement(record, "ShippingCreatedEvent", (orderId, payload) -> {
            Order order = trouverCommande(orderId);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.SHIPPING_CREATED);
            orderDomainService.appliquerTransitionStatut(order, OrderStatus.CONFIRMED);
            orderRepository.sauvegarder(order);

            publierEvenementsAggregat(order);
            log.info("Expédition créée → commande confirmée : orderId={}", orderId);
        });
    }

    // --- Méthodes utilitaires ---

    private void traiterEvenement(ConsumerRecord<String, String> record,
                                   String eventType,
                                   EvenementHandler handler) {
        try {
            Map<?, ?> payload = objectMapper.readValue(record.value(), Map.class);
            String eventIdStr = (String) payload.get("eventId");
            String orderIdStr = record.key();

            if (eventIdStr == null) {
                log.warn("Événement reçu sans eventId, ignoré : topic={}", record.topic());
                return;
            }

            UUID eventId = UUID.fromString(eventIdStr);
            UUID orderId = UUID.fromString(orderIdStr);

            // Vérification d'idempotence
            if (processedEventRepository.existsById(eventId)) {
                log.debug("Événement déjà traité, ignoré : eventId={}, type={}", eventId, eventType);
                return;
            }

            handler.handle(orderId, payload);

            // Enregistrement pour idempotence
            ProcessedEventEntity processed = new ProcessedEventEntity();
            processed.setEventId(eventId);
            processed.setEventType(eventType);
            processedEventRepository.save(processed);

        } catch (Exception e) {
            log.error("Erreur lors du traitement de l'événement : topic={}, key={}",
                    record.topic(), record.key(), e);
            throw new RuntimeException("Erreur de traitement d'événement", e);
        }
    }

    private Order trouverCommande(UUID orderId) {
        return orderRepository.trouverParId(orderId)
                .orElseThrow(() -> new IllegalStateException("Commande introuvable : " + orderId));
    }

    private void publierEvenementsAggregat(Order order) {
        order.collecterEvenements().forEach(event -> {
            String eventType = event.getClass().getSimpleName();
            String version = "1.0";
            eventPublisher.publierEvenement(order.getId(), eventType, version, event);
        });
    }

    @FunctionalInterface
    private interface EvenementHandler {
        void handle(UUID orderId, Map<?, ?> payload) throws Exception;
    }
}
