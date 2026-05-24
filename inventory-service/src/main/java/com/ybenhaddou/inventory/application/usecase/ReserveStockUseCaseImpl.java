package com.ybenhaddou.inventory.application.usecase;

import com.ybenhaddou.inventory.application.command.ReserveStockCommand;
import com.ybenhaddou.inventory.domain.event.StockReservationFailedEvent;
import com.ybenhaddou.inventory.domain.event.StockReservedEvent;
import com.ybenhaddou.inventory.domain.model.InventoryItem;
import com.ybenhaddou.inventory.domain.port.in.ReserveStockUseCase;
import com.ybenhaddou.inventory.domain.port.out.EventPublisher;
import com.ybenhaddou.inventory.domain.port.out.InventoryRepository;
import com.ybenhaddou.inventory.domain.port.out.ProcessedEventRepository;
import com.ybenhaddou.inventory.domain.service.InventoryDomainService;
import com.ybenhaddou.inventory.infrastructure.redis.InventoryRedisCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implémentation du cas d'usage de réservation de stock.
 * <p>
 * Orchestre :
 * <ol>
 *   <li>Vérification de l'idempotence (événement déjà traité ?)</li>
 *   <li>Validation de la disponibilité du stock pour tous les articles</li>
 *   <li>Réservation atomique du stock</li>
 *   <li>Invalidation du cache Redis</li>
 *   <li>Publication du résultat (succès ou échec)</li>
 * </ol>
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class ReserveStockUseCaseImpl implements ReserveStockUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReserveStockUseCaseImpl.class);

    private final InventoryRepository inventoryRepository;
    private final EventPublisher eventPublisher;
    private final ProcessedEventRepository processedEventRepository;
    private final InventoryDomainService inventoryDomainService;
    private final InventoryRedisCache inventoryRedisCache;

    public ReserveStockUseCaseImpl(InventoryRepository inventoryRepository,
                                   EventPublisher eventPublisher,
                                   ProcessedEventRepository processedEventRepository,
                                   InventoryDomainService inventoryDomainService,
                                   InventoryRedisCache inventoryRedisCache) {
        this.inventoryRepository = inventoryRepository;
        this.eventPublisher = eventPublisher;
        this.processedEventRepository = processedEventRepository;
        this.inventoryDomainService = inventoryDomainService;
        this.inventoryRedisCache = inventoryRedisCache;
    }

    @Override
    @Transactional
    public void reserverStock(ReserveStockCommand command) {
        log.info("Traitement de la réservation de stock : orderId={}, eventId={}",
                command.orderId(), command.eventId());

        // 1. Idempotence : ignorer si déjà traité
        if (processedEventRepository.existeDejaTraite(command.eventId())) {
            log.warn("Événement déjà traité, ignoré : eventId={}", command.eventId());
            return;
        }

        // 2. Construire la map productId → quantité demandée
        Map<String, Integer> itemsParProduit = command.items().stream()
                .collect(Collectors.toMap(
                        ReserveStockCommand.ArticleCommande::productId,
                        ReserveStockCommand.ArticleCommande::quantite
                ));

        List<String> productIds = List.copyOf(itemsParProduit.keySet());

        // 3. Charger le stock actuel pour tous les produits concernés
        List<InventoryItem> stockActuel = inventoryRepository.trouverParProductIds(productIds);

        // 4. Valider la disponibilité (vérification "tout ou rien")
        String productIdManquant = inventoryDomainService.validerDisponibilite(
                itemsParProduit, stockActuel);

        if (productIdManquant != null) {
            // Stock insuffisant : publier l'événement d'échec et marquer comme traité
            log.warn("Stock insuffisant pour orderId={}, productId={}",
                    command.orderId(), productIdManquant);

            processedEventRepository.marquerCommeTraite(command.eventId(),
                    "OrderCreatedEvent");

            StockReservationFailedEvent echecEvent = new StockReservationFailedEvent(
                    command.orderId(),
                    command.customerId(),
                    "Stock insuffisant pour le produit : " + productIdManquant,
                    productIdManquant
            );
            eventPublisher.publierEvenement(
                    command.orderId(),
                    StockReservationFailedEvent.EVENT_TYPE,
                    StockReservationFailedEvent.EVENT_VERSION,
                    echecEvent
            );
            return;
        }

        // 5. Réserver le stock pour chaque article
        List<InventoryItem> itemsMisAJour = stockActuel.stream()
                .map(item -> {
                    int quantite = itemsParProduit.get(item.getProductId());
                    item.reserverStock(quantite);
                    return item;
                })
                .toList();

        // 6. Persister les modifications
        inventoryRepository.sauvegarderTous(itemsMisAJour);

        // 7. Invalider le cache Redis pour les produits modifiés
        productIds.forEach(inventoryRedisCache::invaliderCache);

        // 8. Marquer l'événement comme traité
        processedEventRepository.marquerCommeTraite(command.eventId(), "OrderCreatedEvent");

        // 9. Publier l'événement de succès
        List<StockReservedEvent.LigneReservee> lignesReservees = command.items().stream()
                .map(item -> new StockReservedEvent.LigneReservee(
                        item.productId(), item.quantite()))
                .toList();

        StockReservedEvent succesEvent = new StockReservedEvent(
                command.orderId(),
                command.customerId(),
                lignesReservees
        );
        eventPublisher.publierEvenement(
                command.orderId(),
                StockReservedEvent.EVENT_TYPE,
                StockReservedEvent.EVENT_VERSION,
                succesEvent
        );

        log.info("Stock réservé avec succès pour orderId={}", command.orderId());
    }
}
