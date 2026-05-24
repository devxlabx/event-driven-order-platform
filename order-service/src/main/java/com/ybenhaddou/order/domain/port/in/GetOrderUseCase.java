package com.ybenhaddou.order.domain.port.in;

import com.ybenhaddou.order.domain.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Port entrant pour la consultation des commandes.
 *
 * @author Yassim BEN HADDOU
 */
public interface GetOrderUseCase {

    /**
     * Récupère le détail d'une commande par son identifiant.
     *
     * @param orderId identifiant de la commande
     * @return la commande trouvée
     * @throws com.ybenhaddou.order.infrastructure.persistence.adapter.OrderNotFoundException si introuvable
     */
    Order obtenirCommande(UUID orderId);

    /**
     * Récupère la liste paginée de toutes les commandes.
     *
     * @param pageable paramètres de pagination
     * @return page de commandes
     */
    Page<Order> listerCommandes(Pageable pageable);
}
