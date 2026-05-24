package com.ybenhaddou.inventory.domain.port.in;

import com.ybenhaddou.inventory.domain.model.InventoryItem;

import java.util.List;

/**
 * Port entrant : cas d'usage de consultation du stock.
 * <p>
 * Expose les opérations de lecture du stock, utilisées par le contrôleur REST.
 * Les résultats sont mis en cache Redis (TTL 5 minutes).
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public interface GetInventoryUseCase {

    /**
     * Récupère tous les articles d'inventaire.
     *
     * @return liste complète du stock
     */
    List<InventoryItem> obtenirToutLeStock();

    /**
     * Récupère le stock d'un produit spécifique.
     *
     * @param productId identifiant du produit
     * @return l'article d'inventaire correspondant
     * @throws com.ybenhaddou.inventory.infrastructure.persistence.adapter.InventoryItemNotFoundException
     *         si le produit n'existe pas
     */
    InventoryItem obtenirStockParProduit(String productId);

    /**
     * Initialise le stock de démonstration avec un jeu de produits prédéfinis.
     * <p>
     * Utilisé pour les environnements de démonstration et de test.
     * Remet le stock à zéro avant l'initialisation.
     * </p>
     *
     * @return liste des articles créés
     */
    List<InventoryItem> initialiserStockDemo();
}
