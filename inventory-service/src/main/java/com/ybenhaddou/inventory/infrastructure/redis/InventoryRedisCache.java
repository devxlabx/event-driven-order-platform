package com.ybenhaddou.inventory.infrastructure.redis;

import com.ybenhaddou.inventory.domain.model.InventoryItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

/**
 * Cache Redis pour les niveaux de stock.
 * <p>
 * Stratégie : cache-aside (lecture avec lazy-loading, invalidation explicite).
 * TTL : 5 minutes par entrée.
 * Préfixe des clés : {@code inventory:stock:{productId}}
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class InventoryRedisCache {

    private static final Logger log = LoggerFactory.getLogger(InventoryRedisCache.class);

    /** Préfixe des clés Redis pour le stock. */
    private static final String CACHE_KEY_PREFIX = "inventory:stock:";

    /** Durée de vie du cache : 5 minutes. */
    private static final Duration TTL = Duration.ofMinutes(5);

    private final RedisTemplate<String, Object> redisTemplate;

    public InventoryRedisCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Récupère un article du cache Redis.
     *
     * @param productId identifiant du produit
     * @return l'article si présent en cache, null sinon (cache miss)
     */
    public InventoryItem obtenirDepuisCache(String productId) {
        String cle = construireCle(productId);
        try {
            Object valeur = redisTemplate.opsForValue().get(cle);
            if (valeur instanceof InventoryItem item) {
                log.debug("Cache hit pour le produit : {}", productId);
                return item;
            }
        } catch (Exception e) {
            log.warn("Erreur lors de la lecture du cache Redis pour '{}' : {}", productId, e.getMessage());
        }
        return null;
    }

    /**
     * Met en cache un article d'inventaire avec TTL de 5 minutes.
     *
     * @param item article à mettre en cache
     */
    public void mettreEnCache(InventoryItem item) {
        String cle = construireCle(item.getProductId());
        try {
            redisTemplate.opsForValue().set(cle, item, TTL);
            log.debug("Article mis en cache Redis : {}", item.getProductId());
        } catch (Exception e) {
            log.warn("Erreur lors de l'écriture en cache Redis pour '{}' : {}", item.getProductId(), e.getMessage());
        }
    }

    /**
     * Invalide le cache pour un produit spécifique après une modification.
     *
     * @param productId identifiant du produit dont le cache doit être invalidé
     */
    public void invaliderCache(String productId) {
        String cle = construireCle(productId);
        try {
            redisTemplate.delete(cle);
            log.debug("Cache invalidé pour le produit : {}", productId);
        } catch (Exception e) {
            log.warn("Erreur lors de l'invalidation du cache Redis pour '{}' : {}", productId, e.getMessage());
        }
    }

    /**
     * Vide tout le cache d'inventaire (utilisé lors de la réinitialisation).
     */
    public void viderToutLeCache() {
        try {
            Set<String> cles = redisTemplate.keys(CACHE_KEY_PREFIX + "*");
            if (cles != null && !cles.isEmpty()) {
                redisTemplate.delete(cles);
                log.info("Cache Redis d'inventaire vidé : {} clés supprimées", cles.size());
            }
        } catch (Exception e) {
            log.warn("Erreur lors du vidage du cache Redis : {}", e.getMessage());
        }
    }

    /**
     * Construit la clé Redis pour un produit donné.
     *
     * @param productId identifiant du produit
     * @return clé Redis formatée
     */
    private String construireCle(String productId) {
        return CACHE_KEY_PREFIX + productId;
    }
}
