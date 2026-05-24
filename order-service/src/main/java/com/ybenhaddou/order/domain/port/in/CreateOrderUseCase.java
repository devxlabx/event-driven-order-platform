package com.ybenhaddou.order.domain.port.in;

import com.ybenhaddou.order.application.command.CreateOrderCommand;
import com.ybenhaddou.order.domain.model.Order;

/**
 * Port entrant pour la création d'une commande.
 *
 * @author Yassim BEN HADDOU
 */
public interface CreateOrderUseCase {

    /**
     * Crée une nouvelle commande à partir de la commande applicative.
     *
     * @param command données nécessaires à la création
     * @return la commande créée avec son identifiant généré
     */
    Order creerCommande(CreateOrderCommand command);
}
