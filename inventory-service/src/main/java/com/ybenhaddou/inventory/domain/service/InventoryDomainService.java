package com.ybenhaddou.inventory.domain.service;

import com.ybenhaddou.inventory.domain.model.InventoryItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service de domaine encapsulant la logique métier transversale des stocks.
 * <p>
 * Coordonne les opérations qui impliquent plusieurs articles d'inventaire,
 * notamment la réservation atomique de plusieurs produits pour une commande.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class InventoryDomainService {

    private static final Logger log = LoggerFactory.getLogger(InventoryDomainService.class);

    /**
     * Valide que tous les articles d'une commande sont disponibles avant de réserver.
     * <p>
     * Principe du "tout ou rien" : si un seul article est indisponible,
     * aucune réservation n'est effectuée.
     * </p>
     *
     * @param itemsParProduit map productId → quantité demandée
     * @param stockActuel     liste des items en stock pour ces produits
     * @return null si tout est disponible, sinon le productId manquant
     */
    public String validerDisponibilite(Map<String, Integer> itemsParProduit,
                                       List<InventoryItem> stockActuel) {
        for (InventoryItem item : stockActuel) {
            Integer quantiteDemandee = itemsParProduit.get(item.getProductId());
            if (quantiteDemandee != null && !item.estDisponible(quantiteDemandee)) {
                log.warn("Stock insuffisant pour le produit '{}' : disponible={}, demandé={}",
                        item.getProductId(), item.getAvailableQuantity(), quantiteDemandee);
                return item.getProductId();
            }
        }

        // Vérifier que tous les produits demandés sont présents en stock
        for (String productId : itemsParProduit.keySet()) {
            boolean trouve = stockActuel.stream()
                    .anyMatch(i -> i.getProductId().equals(productId));
            if (!trouve) {
                log.warn("Produit inconnu dans le catalogue : '{}'", productId);
                return productId;
            }
        }

        return null;
    }

    /**
     * Calcule le taux d'utilisation du stock pour un article.
     *
     * @param item article d'inventaire
     * @return taux de réservation entre 0.0 et 1.0
     */
    public double calculerTauxUtilisation(InventoryItem item) {
        int total = item.getQuantiteTotale();
        if (total == 0) {
            return 0.0;
        }
        return (double) item.getReservedQuantity() / total;
    }
}
