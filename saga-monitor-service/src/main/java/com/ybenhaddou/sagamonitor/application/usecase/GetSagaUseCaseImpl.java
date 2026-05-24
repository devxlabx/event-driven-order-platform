package com.ybenhaddou.sagamonitor.application.usecase;

import com.ybenhaddou.sagamonitor.domain.model.SagaEvent;
import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;
import com.ybenhaddou.sagamonitor.domain.port.in.GetSagaUseCase;
import com.ybenhaddou.sagamonitor.domain.port.out.SagaEventRepositoryPort;
import com.ybenhaddou.sagamonitor.domain.port.out.SagaRedisRepositoryPort;
import com.ybenhaddou.sagamonitor.domain.port.out.SagaStateRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implémentation du cas d'usage de consultation des sagas.
 * <p>
 * Applique la stratégie Cache-Aside : Redis en priorité, PostgreSQL en fallback.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
@Transactional(readOnly = true)
public class GetSagaUseCaseImpl implements GetSagaUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetSagaUseCaseImpl.class);

    private final SagaStateRepositoryPort sagaStateRepository;
    private final SagaEventRepositoryPort sagaEventRepository;
    private final SagaRedisRepositoryPort sagaRedisRepository;

    public GetSagaUseCaseImpl(SagaStateRepositoryPort sagaStateRepository,
                               SagaEventRepositoryPort sagaEventRepository,
                               SagaRedisRepositoryPort sagaRedisRepository) {
        this.sagaStateRepository = sagaStateRepository;
        this.sagaEventRepository = sagaEventRepository;
        this.sagaRedisRepository = sagaRedisRepository;
    }

    @Override
    public List<SagaState> obtenirToutesSagas(SagaStatus status) {
        log.debug("[USE_CASE] Récupération toutes sagas - filtre statut={}", status);
        return sagaStateRepository.trouverTout(status);
    }

    @Override
    public Optional<SagaState> obtenirSaga(UUID orderId) {
        log.debug("[USE_CASE] Récupération saga - orderId={}", orderId);

        // Stratégie Cache-Aside : Redis d'abord
        Optional<SagaState> sagaCachee = sagaRedisRepository.trouver(orderId);
        if (sagaCachee.isPresent()) {
            log.debug("[USE_CASE] Cache Redis hit pour orderId={}", orderId);
            return sagaCachee;
        }

        // Fallback sur PostgreSQL
        log.debug("[USE_CASE] Cache Redis miss, requête PostgreSQL pour orderId={}", orderId);
        Optional<SagaState> sagaBdd = sagaStateRepository.trouverParOrderId(orderId);

        // Re-peupler le cache si trouvé
        sagaBdd.ifPresent(saga -> {
            sagaRedisRepository.sauvegarder(saga);
            log.debug("[USE_CASE] Cache Redis rechargé pour orderId={}", orderId);
        });

        return sagaBdd;
    }

    @Override
    public List<SagaEvent> obtenirTimeline(UUID orderId) {
        log.debug("[USE_CASE] Récupération timeline - orderId={}", orderId);
        return sagaEventRepository.trouverParOrderIdOrdreChronologique(orderId);
    }
}
