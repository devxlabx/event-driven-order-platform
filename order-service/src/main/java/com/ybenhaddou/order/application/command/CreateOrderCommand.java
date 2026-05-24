package com.ybenhaddou.order.application.command;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Commande applicative pour la création d'une commande.
 * Objet immuable transportant les données nécessaires du contrôleur au cas d'usage.
 *
 * @author Yassim BEN HADDOU
 */
public record CreateOrderCommand(
        UUID customerId,
        List<ItemCommand> items,
        String currency
) {
    /**
     * Représente un article dans la commande.
     */
    public record ItemCommand(
            String productId,
            int quantity,
            BigDecimal unitPrice
    ) {}
}
