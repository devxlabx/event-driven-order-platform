package com.ybenhaddou.inventory.application.usecase;

import com.ybenhaddou.inventory.domain.model.InventoryItem;
import com.ybenhaddou.inventory.domain.port.in.GetInventoryUseCase;
import com.ybenhaddou.inventory.domain.port.out.InventoryRepository;
import com.ybenhaddou.inventory.infrastructure.persistence.adapter.InventoryItemNotFoundException;
import com.ybenhaddou.inventory.infrastructure.redis.InventoryRedisCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implémentation du cas d'usage de consultation du stock.
 * <p>
 * Exploite le cache Redis pour les lectures fréquentes.
 * En cas de cache miss, charge depuis PostgreSQL et met en cache.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class GetInventoryUseCaseImpl implements GetInventoryUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetInventoryUseCaseImpl.class);

    private final InventoryRepository inventoryRepository;
    private final InventoryRedisCache inventoryRedisCache;

    public GetInventoryUseCaseImpl(InventoryRepository inventoryRepository,
                                   InventoryRedisCache inventoryRedisCache) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryRedisCache = inventoryRedisCache;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryItem> obtenirToutLeStock() {
        log.debug("Récupération de la liste complète du stock");
        return inventoryRepository.trouverTous();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryItem obtenirStockParProduit(String productId) {
        log.debug("Récupération du stock pour le produit : {}", productId);

        // Tentative de récupération depuis le cache Redis
        InventoryItem cached = inventoryRedisCache.obtenirDepuisCache(productId);
        if (cached != null) {
            log.debug("Cache hit Redis pour le produit : {}", productId);
            return cached;
        }

        // Cache miss : chargement depuis la base de données
        InventoryItem item = inventoryRepository.trouverParProductId(productId)
                .orElseThrow(() -> new InventoryItemNotFoundException(
                        "Produit non trouvé dans l'inventaire : " + productId));

        // Mise en cache pour les prochaines requêtes
        inventoryRedisCache.mettreEnCache(item);
        return item;
    }

    @Override
    @Transactional
    public List<InventoryItem> initialiserStockDemo() {
        log.info("Initialisation du stock de démonstration");

        // Suppression du stock existant
        inventoryRepository.supprimerTous();
        inventoryRedisCache.viderToutLeCache();

        // Création du jeu de données de démonstration
        List<InventoryItem> itemsDemo = List.of(
                new InventoryItem("PROD-001", "Laptop Pro 15\"", 50),
                new InventoryItem("PROD-002", "Souris ergonomique sans fil", 150),
                new InventoryItem("PROD-003", "Clavier mécanique RGB", 75),
                new InventoryItem("PROD-004", "Écran 4K 27 pouces", 30),
                new InventoryItem("PROD-005", "Casque audio Bluetooth", 100),
                new InventoryItem("PROD-006", "Webcam HD 1080p", 60),
                new InventoryItem("PROD-007", "Hub USB-C 7 ports", 200),
                new InventoryItem("PROD-008", "Disque SSD externe 1TB", 80),
                new InventoryItem("PROD-009", "Tapis de souris XXL", 300),
                new InventoryItem("PROD-010", "Lampe de bureau LED", 120)
        );

        List<InventoryItem> itemsCrees = inventoryRepository.sauvegarderTous(itemsDemo);
        log.info("Stock de démonstration initialisé : {} produits créés", itemsCrees.size());
        return itemsCrees;
    }
}
