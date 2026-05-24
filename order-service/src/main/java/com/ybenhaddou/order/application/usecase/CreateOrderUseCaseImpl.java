package com.ybenhaddou.order.application.usecase;

import com.ybenhaddou.order.application.command.CreateOrderCommand;
import com.ybenhaddou.order.domain.event.OrderCreatedEvent;
import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.model.OrderItem;
import com.ybenhaddou.order.domain.port.in.CreateOrderUseCase;
import com.ybenhaddou.order.domain.port.out.EventPublisher;
import com.ybenhaddou.order.domain.port.out.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implémentation du cas d'usage de création de commande.
 * <p>
 * Orchestre : création de l'agrégat → persistance → enregistrement dans l'Outbox.
 * L'ensemble est exécuté dans une seule transaction pour garantir l'atomicité.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class CreateOrderUseCaseImpl implements CreateOrderUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateOrderUseCaseImpl.class);

    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;

    public CreateOrderUseCaseImpl(OrderRepository orderRepository, EventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Order creerCommande(CreateOrderCommand command) {
        log.info("Création d'une commande pour le client : {}", command.customerId());

        // Construction des articles de domaine
        List<OrderItem> items = command.items().stream()
                .map(item -> new OrderItem(item.productId(), item.quantity(), item.unitPrice()))
                .toList();

        // Création de l'agrégat (génère OrderCreatedEvent)
        Order order = Order.creer(command.customerId(), items, command.currency());

        // Persistance de la commande
        Order orderPersistee = orderRepository.sauvegarder(order);

        // Enregistrement dans l'Outbox (dans la même transaction)
        order.collecterEvenements().forEach(event -> {
            if (event instanceof OrderCreatedEvent e) {
                eventPublisher.publierEvenement(
                        orderPersistee.getId(),
                        OrderCreatedEvent.EVENT_TYPE,
                        OrderCreatedEvent.EVENT_VERSION,
                        e
                );
            }
        });

        log.info("Commande créée avec succès : orderId={}", orderPersistee.getId());
        return orderPersistee;
    }
}
