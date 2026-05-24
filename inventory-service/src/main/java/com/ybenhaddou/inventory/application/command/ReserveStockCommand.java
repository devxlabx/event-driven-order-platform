package com.ybenhaddou.inventory.application.command;

import java.util.List;
import java.util.UUID;

/**
 * Commande de réservation de stock pour une commande.
 * <p>
 * Construite à partir d'un {@code OrderCreatedEvent} reçu depuis Kafka.
 * Contient tous les articles à réserver atomiquement.
 * </p>
 *
 * @param eventId    identifiant unique de l'événement source (pour idempotence)
 * @param orderId    identifiant de la commande
 * @param customerId identifiant du client
 * @param items      liste des articles à réserver
 * @author Yassim BEN HADDOU
 */
public record ReserveStockCommand(
        UUID eventId,
        UUID orderId,
        UUID customerId,
        List<ArticleCommande> items
) {
    /**
     * Représente un article à réserver dans la commande.
     *
     * @param productId identifiant du produit
     * @param quantite  quantité à réserver
     */
    public record ArticleCommande(String productId, int quantite) {
    }
}
