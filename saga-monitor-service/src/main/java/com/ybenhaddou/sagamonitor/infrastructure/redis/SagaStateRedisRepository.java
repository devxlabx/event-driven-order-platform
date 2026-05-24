package com.ybenhaddou.sagamonitor.infrastructure.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.domain.port.out.SagaRedisRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Implémentation Redis du repository d'état de saga.
 * <p>
 * Stocke l'état des sagas actives avec clé {@code saga:{orderId}} et TTL de 24h.
 * Utilise la sérialisation JSON via Jackson.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class SagaStateRedisRepository implements SagaRedisRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(SagaStateRedisRepository.class);
    private static final String KEY_PREFIX = "saga:";
    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public SagaStateRedisRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void sauvegarder(SagaState sagaState) {
        String key = construireCle(sagaState.getOrderId());
        try {
            String json = objectMapper.writeValueAsString(sagaState);
            redisTemplate.opsForValue().set(key, json, TTL);
            log.debug("[REDIS] Saga sauvegardée - clé={}", key);
        } catch (Exception e) {
            log.error("[REDIS] Erreur lors de la sauvegarde de la saga - orderId={} : {}",
                    sagaState.getOrderId(), e.getMessage(), e);
        }
    }

    @Override
    public Optional<SagaState> trouver(UUID orderId) {
        String key = construireCle(orderId);
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) {
                return Optional.empty();
            }
            SagaState sagaState = objectMapper.readValue(json, SagaState.class);
            return Optional.of(sagaState);
        } catch (Exception e) {
            log.error("[REDIS] Erreur lors de la récupération de la saga - orderId={} : {}",
                    orderId, e.getMessage(), e);
            return Optional.empty();
        }
    }

    @Override
    public void supprimer(UUID orderId) {
        String key = construireCle(orderId);
        redisTemplate.delete(key);
        log.debug("[REDIS] Saga supprimée du cache - clé={}", key);
    }

    /**
     * Construit la clé Redis pour une saga.
     *
     * @param orderId identifiant de la commande
     * @return clé Redis sous la forme {@code saga:{orderId}}
     */
    private String construireCle(UUID orderId) {
        return KEY_PREFIX + orderId.toString();
    }
}
