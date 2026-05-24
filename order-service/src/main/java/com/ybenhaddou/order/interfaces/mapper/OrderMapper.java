package com.ybenhaddou.order.interfaces.mapper;

import com.ybenhaddou.order.application.command.CreateOrderCommand;
import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.model.OrderItem;
import com.ybenhaddou.order.infrastructure.persistence.entity.OutboxEventEntity;
import com.ybenhaddou.order.interfaces.dto.CreateOrderRequest;
import com.ybenhaddou.order.interfaces.dto.EventResponse;
import com.ybenhaddou.order.interfaces.dto.OrderResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper entre DTOs, commandes applicatives et modèles de domaine.
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class OrderMapper {

    /**
     * Convertit la requête REST en commande applicative.
     */
    public CreateOrderCommand toCommand(CreateOrderRequest request) {
        List<CreateOrderCommand.ItemCommand> items = request.items().stream()
                .map(item -> new CreateOrderCommand.ItemCommand(
                        item.productId(),
                        item.quantity(),
                        item.unitPrice()
                ))
                .toList();

        return new CreateOrderCommand(request.customerId(), items, request.currency());
    }

    /**
     * Convertit le modèle de domaine en DTO de réponse.
     */
    public OrderResponse toResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                itemResponses,
                order.getTotalAmount(),
                order.getCurrency(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    /**
     * Convertit une entité Outbox en DTO de réponse événement.
     */
    public EventResponse toEventResponse(OutboxEventEntity entity) {
        return new EventResponse(
                entity.getId(),
                entity.getEventType(),
                entity.getEventVersion(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getPublishedAt(),
                entity.getRetryCount()
        );
    }

    private OrderResponse.OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderResponse.OrderItemResponse(
                item.getProductId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}
