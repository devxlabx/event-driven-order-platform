package com.ybenhaddou.sagamonitor.application.usecase;

import com.ybenhaddou.sagamonitor.domain.model.SagaEvent;
import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.domain.port.in.TrackSagaEventUseCase;
import com.ybenhaddou.sagamonitor.domain.port.out.*;
import com.ybenhaddou.sagamonitor.domain.service.SagaTrackingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Implémentation du cas d'usage de tracking des événements de saga.
 * <p>
 * Orchestre : récupération état courant → application événement →
 * synchronisation Redis + PostgreSQL → enregistrement timeline.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class TrackSagaEventUseCaseImpl implements TrackSagaEventUseCase {

    private static final Logger log = LoggerFactory.getLogger(TrackSagaEventUseCaseImpl.class);

    private final SagaTrackingService sagaTrackingService;
    private final SagaStateRepositoryPort sagaStateRepository;
    private final SagaEventRepositoryPort sagaEventRepository;
    private final SagaRedisRepositoryPort sagaRedisRepository;
    private final ProcessedEventRepositoryPort processedEventRepository;

    public TrackSagaEventUseCaseImpl(SagaTrackingService sagaTrackingService,
                                      SagaStateRepositoryPort sagaStateRepository,
                                      SagaEventRepositoryPort sagaEventRepository,
                                      SagaRedisRepositoryPort sagaRedisRepository,
                                      ProcessedEventRepositoryPort processedEventRepository) {
        this.sagaTrackingService = sagaTrackingService;
        this.sagaStateRepository = sagaStateRepository;
        this.sagaEventRepository = sagaEventRepository;
        this.sagaRedisRepository = sagaRedisRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @Override
    @Transactional
    public SagaState traiterEvenement(UUID orderId, String eventType, String eventId,
                                       String serviceName, String payload) {
        log.info("[USE_CASE] Traitement événement {} - orderId={} eventId={}", eventType, orderId, eventId);

        // 1. Vérification d'idempotence
        if (processedEventRepository.estDejaTraite(eventId)) {
            log.warn("[USE_CASE] Événement déjà traité, ignoré - eventId={}", eventId);
            return sagaStateRepository.trouverParOrderId(orderId)
                    .orElseThrow(() -> new IllegalStateException("Saga introuvable pour orderId=" + orderId));
        }

        // 2. Récupération ou création de l'état saga
        SagaState sagaState;
        if ("OrderCreatedEvent".equals(eventType)) {
            // Démarrage d'une nouvelle saga
            sagaState = sagaTrackingService.demarrerSaga(orderId);
        } else {
            // Récupération depuis Redis (cache), sinon PostgreSQL
            Optional<SagaState> sagaCachee = sagaRedisRepository.trouver(orderId);
            if (sagaCachee.isPresent()) {
                sagaState = sagaCachee.get();
                log.debug("[USE_CASE] Saga récupérée depuis Redis - orderId={}", orderId);
            } else {
                sagaState = sagaStateRepository.trouverParOrderId(orderId)
                        .orElseGet(() -> {
                            log.warn("[USE_CASE] Saga non trouvée pour orderId={}, création fallback", orderId);
                            return sagaTrackingService.demarrerSaga(orderId);
                        });
                log.debug("[USE_CASE] Saga récupérée depuis PostgreSQL - orderId={}", orderId);
            }
            // 3. Application de l'événement
            sagaState = sagaTrackingService.appliquerEvenement(sagaState, eventType, payload);
        }

        // 4. Persistance dans PostgreSQL
        SagaState sagaPersistee = sagaStateRepository.sauvegarder(sagaState);

        // 5. Mise à jour du cache Redis
        sagaRedisRepository.sauvegarder(sagaPersistee);

        // 6. Enregistrement dans la timeline
        SagaEvent sagaEvent = new SagaEvent(orderId, eventType, eventId, serviceName, payload);
        sagaEventRepository.sauvegarder(sagaEvent);

        // 7. Marquage idempotence
        processedEventRepository.marquerCommeTraite(eventId, eventType);

        log.info("[USE_CASE] Saga mise à jour avec succès - orderId={} etape={} statut={}",
                orderId, sagaPersistee.getCurrentStep(), sagaPersistee.getStatus());

        return sagaPersistee;
    }
}
