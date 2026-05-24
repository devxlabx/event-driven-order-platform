package com.ybenhaddou.order.application.usecase;

import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.port.in.GetOrderUseCase;
import com.ybenhaddou.order.domain.port.out.OrderRepository;
import com.ybenhaddou.order.infrastructure.persistence.adapter.OrderNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implémentation du cas d'usage de consultation des commandes.
 *
 * @author Yassim BEN HADDOU
 */
@Service
@Transactional(readOnly = true)
public class GetOrderUseCaseImpl implements GetOrderUseCase {

    private final OrderRepository orderRepository;

    public GetOrderUseCaseImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Order obtenirCommande(UUID orderId) {
        return orderRepository.trouverParId(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Commande introuvable avec l'identifiant : " + orderId));
    }

    @Override
    public Page<Order> listerCommandes(Pageable pageable) {
        return orderRepository.trouverTout(pageable);
    }
}
