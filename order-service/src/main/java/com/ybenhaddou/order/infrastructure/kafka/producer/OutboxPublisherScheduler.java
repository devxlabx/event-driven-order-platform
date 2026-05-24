package com.ybenhaddou.order.infrastructure.kafka.producer;

import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity;
import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity.OutboxStatus;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Scheduler de publication des événements de l'Outbox vers Kafka.
 * <p>
 * S'exécute périodiquement pour traiter les événements en statut PENDING.
 * En cas d'échec Kafka, le compteur de tentatives est incrémenté.
 * Après 3 échecs, le statut passe à FAILED pour permettre une reprise manuelle.
 * </p>
 * <p>
 * Note : la mise à jour du statut post-publication est exécutée dans une nouvelle
 * transaction via {@link TransactionTemplate} car le callback {@code whenComplete}
 * de Kafka s'exécute de manière asynchrone, hors du contexte transactionnel initial.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OutboxPublisherScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisherScheduler.class);
    private static final int BATCH_SIZE = 50;
    private static final int MAX_RETRIES = 3;

    private final JpaOutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TransactionTemplate transactionTemplate;

    public OutboxPublisherScheduler(JpaOutboxEventRepository outboxRepository,
                                    KafkaTemplate<String, String> kafkaTemplate,
                                    PlatformTransactionManager transactionManager) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * Publie les événements PENDING de l'Outbox vers Kafka.
     * Exécuté périodiquement avec un délai initial configurable.
     */
    @Scheduled(fixedDelayString = "${app.outbox.scheduler.delay-ms:5000}",
               initialDelayString = "${app.outbox.scheduler.initial-delay-ms:5000}")
    @Transactional(readOnly = true)
    public void publierEvenementsOutbox() {
        List<OutboxEventEntity> evenementsPending = outboxRepository.trouverParStatut(
                OutboxStatus.PENDING, PageRequest.of(0, BATCH_SIZE));

        if (evenementsPending.isEmpty()) {
            return;
        }

        log.debug("Traitement de {} événement(s) depuis l'Outbox", evenementsPending.size());

        for (OutboxEventEntity evenement : evenementsPending) {
            publierEvenement(evenement);
        }
    }

    private void publierEvenement(OutboxEventEntity evenement) {
        String topicName = resolveTopicName(evenement.getEventType());
        UUID evenementId = evenement.getId();

        try {
            kafkaTemplate.send(topicName, evenement.getAggregateId().toString(), evenement.getPayload())
                    .whenComplete((result, ex) -> {
                        // Exécution dans une nouvelle transaction car ce callback est asynchrone
                        if (ex == null) {
                            mettreAJourStatutPublie(evenementId);
                        } else {
                            mettreAJourStatutEchoue(evenementId, ex);
                        }
                    });
        } catch (Exception e) {
            mettreAJourStatutEchoue(evenementId, e);
        }
    }

    /**
     * Marque l'événement comme PUBLISHED dans une nouvelle transaction.
     */
    private void mettreAJourStatutPublie(UUID evenementId) {
        transactionTemplate.executeWithoutResult(status -> {
            outboxRepository.findById(evenementId).ifPresent(evt -> {
                evt.setStatus(OutboxStatus.PUBLISHED);
                evt.setPublishedAt(Instant.now());
                outboxRepository.save(evt);
                log.debug("Événement publié avec succès : id={}, type={}", evt.getId(), evt.getEventType());
            });
        });
    }

    /**
     * Incrémente le compteur de tentatives et marque FAILED si le seuil est atteint.
     */
    private void mettreAJourStatutEchoue(UUID evenementId, Throwable cause) {
        transactionTemplate.executeWithoutResult(status -> {
            outboxRepository.findById(evenementId).ifPresent(evt -> {
                evt.setRetryCount(evt.getRetryCount() + 1);
                if (evt.getRetryCount() >= MAX_RETRIES) {
                    evt.setStatus(OutboxStatus.FAILED);
                    log.error("Événement marqué FAILED après {} tentatives : id={}, type={}",
                            evt.getRetryCount(), evt.getId(), evt.getEventType(), cause);
                } else {
                    log.warn("Échec de publication, nouvelle tentative prévue : id={}, tentative={}/{}",
                            evt.getId(), evt.getRetryCount(), MAX_RETRIES, cause);
                }
                outboxRepository.save(evt);
            });
        });
    }

    /**
     * Résout le nom du topic Kafka en fonction du type d'événement.
     *
     * @param eventType type de l'événement
     * @return nom du topic correspondant
     */
    private String resolveTopicName(String eventType) {
        return switch (eventType) {
            case "OrderCreatedEvent" -> "order.created";
            case "OrderConfirmedEvent" -> "order.confirmed";
            case "OrderCancelledEvent" -> "order.cancelled";
            default -> "order.events";
        };
    }
}
