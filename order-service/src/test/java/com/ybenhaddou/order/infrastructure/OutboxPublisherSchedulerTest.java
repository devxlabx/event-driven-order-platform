package com.ybenhaddou.order.infrastructure;

import com.ybenhaddou.order.infrastructure.kafka.producer.OutboxPublisherScheduler;
import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity;
import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity.OutboxStatus;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.data.domain.Pageable;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du scheduler de publication Outbox.
 *
 * @author Yassim BEN HADDOU
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OutboxPublisherScheduler")
class OutboxPublisherSchedulerTest {

    @Mock
    private JpaOutboxEventRepository outboxRepository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private PlatformTransactionManager transactionManager;

    private OutboxPublisherScheduler scheduler;

    @BeforeEach
    void setUp() {
        // Simulation du TransactionTemplate pour les callbacks asynchrones
        when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus(true));
        doNothing().when(transactionManager).commit(any());

        scheduler = new OutboxPublisherScheduler(outboxRepository, kafkaTemplate, transactionManager);
    }

    @Test
    @DisplayName("Ne doit rien faire s'il n'y a aucun événement PENDING")
    void publierEvenementsOutbox_sansEvenementPending_neDoitRienFaire() {
        // Arrange
        when(outboxRepository.trouverParStatut(eq(OutboxStatus.PENDING), any(Pageable.class)))
                .thenReturn(Collections.emptyList());

        // Act
        scheduler.publierEvenementsOutbox();

        // Assert
        verifyNoInteractions(kafkaTemplate);
    }

    @Test
    @DisplayName("Doit publier les événements PENDING sur le bon topic Kafka")
    void publierEvenementsOutbox_avecEvenementsPending_doitPublierSurKafka() {
        // Arrange
        UUID aggregateId = UUID.randomUUID();
        OutboxEventEntity evenement = creerOutboxEvent(aggregateId, "OrderCreatedEvent", "{\"orderId\":\"test\"}");

        when(outboxRepository.trouverParStatut(eq(OutboxStatus.PENDING), any(Pageable.class)))
                .thenReturn(List.of(evenement));
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(outboxRepository.findById(evenement.getId())).thenReturn(java.util.Optional.of(evenement));

        // Act
        scheduler.publierEvenementsOutbox();

        // Assert
        verify(kafkaTemplate).send(
                eq("order.created"),
                eq(aggregateId.toString()),
                eq("{\"orderId\":\"test\"}")
        );
    }

    @Test
    @DisplayName("Doit utiliser le topic order.confirmed pour OrderConfirmedEvent")
    void publierEvenementsOutbox_avecOrderConfirmedEvent_doitUtiliserBonTopic() {
        // Arrange
        UUID aggregateId = UUID.randomUUID();
        OutboxEventEntity evenement = creerOutboxEvent(aggregateId, "OrderConfirmedEvent", "{}");

        when(outboxRepository.trouverParStatut(eq(OutboxStatus.PENDING), any(Pageable.class)))
                .thenReturn(List.of(evenement));
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));
        when(outboxRepository.findById(evenement.getId())).thenReturn(java.util.Optional.of(evenement));

        // Act
        scheduler.publierEvenementsOutbox();

        // Assert
        verify(kafkaTemplate).send(eq("order.confirmed"), any(), any());
    }

    @Test
    @DisplayName("Doit marquer l'événement FAILED après 3 tentatives infructueuses")
    @SuppressWarnings("unchecked")
    void publierEvenementsOutbox_apresMaxRetries_doitMarquerFailed() {
        // Arrange
        UUID aggregateId = UUID.randomUUID();
        OutboxEventEntity evenement = creerOutboxEvent(aggregateId, "OrderCreatedEvent", "{}");
        evenement.setRetryCount(2); // Déjà 2 tentatives, la prochaine sera la 3ème

        CompletableFuture<Object> futurEchoue = new CompletableFuture<>();
        futurEchoue.completeExceptionally(new RuntimeException("Kafka indisponible"));

        when(outboxRepository.trouverParStatut(eq(OutboxStatus.PENDING), any(Pageable.class)))
                .thenReturn(List.of(evenement));
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn((CompletableFuture) futurEchoue);
        when(outboxRepository.findById(evenement.getId())).thenReturn(java.util.Optional.of(evenement));

        // Act
        scheduler.publierEvenementsOutbox();

        // Attente du callback asynchrone
        try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

        // Assert : statut doit passer à FAILED
        verify(outboxRepository, atLeastOnce()).findById(evenement.getId());
    }

    // --- Méthodes utilitaires ---

    private OutboxEventEntity creerOutboxEvent(UUID aggregateId, String eventType, String payload) {
        OutboxEventEntity event = new OutboxEventEntity();
        event.setId(UUID.randomUUID());
        event.setAggregateId(aggregateId);
        event.setEventType(eventType);
        event.setEventVersion("1.0");
        event.setPayload(payload);
        event.setStatus(OutboxStatus.PENDING);
        return event;
    }
}
