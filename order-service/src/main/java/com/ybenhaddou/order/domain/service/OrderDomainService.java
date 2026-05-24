package com.ybenhaddou.order.domain.service;

import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service de domaine encapsulant la logique métier transversale des commandes.
 * <p>
 * Utilisé pour les opérations qui ne font pas naturellement partie d'un seul
 * agrégat ou qui nécessitent une coordination entre plusieurs agrégats.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class OrderDomainService {

    private static final Logger log = LoggerFactory.getLogger(OrderDomainService.class);

    /**
     * Applique une transition de statut à une commande en journalisant l'opération.
     *
     * @param order         commande à mettre à jour
     * @param nouveauStatut nouveau statut à appliquer
     */
    public void appliquerTransitionStatut(Order order, OrderStatus nouveauStatut) {
        OrderStatus ancienStatut = order.getStatus();
        order.changerStatut(nouveauStatut);
        log.info("Transition de statut appliquée : orderId={}, {} → {}",
                order.getId(), ancienStatut, nouveauStatut);
    }

    /**
     * Vérifie si une commande peut encore être annulée.
     *
     * @param order commande à vérifier
     * @return true si la commande n'est pas encore terminale
     */
    public boolean peutEtreAnnulee(Order order) {
        return order.getStatus() != OrderStatus.CONFIRMED
                && order.getStatus() != OrderStatus.CANCELLED;
    }
}
