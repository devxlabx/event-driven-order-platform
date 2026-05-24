package com.ybenhaddou.order.infrastructure.persistence.adapter;

import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.model.OrderItem;
import com.ybenhaddou.order.domain.port.out.OrderRepository;
import com.ybenhaddou.order.infrastructure.persistence.entity.OrderEntity;
import com.ybenhaddou.order.infrastructure.persistence.entity.OrderItemEntity;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaOrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptateur de persistance implémentant le port sortant {@link OrderRepository}.
 * <p>
 * Assure la traduction entre le modèle de domaine et les entités JPA.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OrderPersistenceAdapter implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;

    public OrderPersistenceAdapter(JpaOrderRepository jpaOrderRepository) {
        this.jpaOrderRepository = jpaOrderRepository;
    }

    @Override
    public Order sauvegarder(Order order) {
        OrderEntity entity = toEntity(order);
        OrderEntity sauvegarde = jpaOrderRepository.save(entity);
        return toDomain(sauvegarde);
    }

    @Override
    public Optional<Order> trouverParId(UUID id) {
        return jpaOrderRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Page<Order> trouverTout(Pageable pageable) {
        return jpaOrderRepository.findAll(pageable).map(this::toDomain);
    }

    // --- Mappings Domaine → Entité ---

    private OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setId(order.getId());
        entity.setCustomerId(order.getCustomerId());
        entity.setStatus(order.getStatus());
        entity.setTotalAmount(order.getTotalAmount());
        entity.setCurrency(order.getCurrency());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());

        List<OrderItemEntity> itemEntities = order.getItems().stream()
                .map(item -> {
                    OrderItemEntity itemEntity = new OrderItemEntity();
                    itemEntity.setProductId(item.getProductId());
                    itemEntity.setQuantity(item.getQuantity());
                    itemEntity.setUnitPrice(item.getUnitPrice());
                    itemEntity.setOrder(entity);
                    return itemEntity;
                })
                .toList();

        entity.setItems(itemEntities);
        return entity;
    }

    // --- Mappings Entité → Domaine ---

    private Order toDomain(OrderEntity entity) {
        Order order = new Order();
        order.setId(entity.getId());
        order.setCustomerId(entity.getCustomerId());
        order.setStatus(entity.getStatus());
        order.setTotalAmount(entity.getTotalAmount());
        order.setCurrency(entity.getCurrency());
        order.setCreatedAt(entity.getCreatedAt());
        order.setUpdatedAt(entity.getUpdatedAt());

        List<OrderItem> items = entity.getItems().stream()
                .map(i -> new OrderItem(i.getProductId(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        order.setItems(items);

        return order;
    }
}
