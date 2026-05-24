package com.ybenhaddou.order.infrastructure.persistence.repository;

import com.ybenhaddou.order.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repository JPA pour les entités commande.
 *
 * @author Yassim BEN HADDOU
 */
public interface JpaOrderRepository extends JpaRepository<OrderEntity, UUID> {
}
