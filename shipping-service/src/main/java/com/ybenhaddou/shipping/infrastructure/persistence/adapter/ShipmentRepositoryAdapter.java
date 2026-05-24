package com.ybenhaddou.shipping.infrastructure.persistence.adapter;

import com.ybenhaddou.shipping.domain.model.Shipment;
import com.ybenhaddou.shipping.domain.model.ShipmentStatus;
import com.ybenhaddou.shipping.domain.port.out.ShipmentRepository;
import com.ybenhaddou.shipping.infrastructure.persistence.entity.ShipmentEntity;
import com.ybenhaddou.shipping.infrastructure.persistence.repository.JpaShipmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ShipmentRepositoryAdapter implements ShipmentRepository {

    private final JpaShipmentRepository jpaRepository;

    public ShipmentRepositoryAdapter(JpaShipmentRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Shipment save(Shipment shipment) {
        ShipmentEntity entity = toEntity(shipment);
        ShipmentEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Shipment> findByOrderId(UUID orderId) {
        return jpaRepository.findByOrderId(orderId).map(this::toDomain);
    }

    @Override
    public Page<Shipment> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::toDomain);
    }

    private ShipmentEntity toEntity(Shipment shipment) {
        return new ShipmentEntity(
            shipment.getId(),
            shipment.getOrderId(),
            shipment.getStatus().name(),
            shipment.getCarrier(),
            shipment.getTrackingNumber(),
            shipment.getCreatedAt()
        );
    }

    private Shipment toDomain(ShipmentEntity entity) {
        return new Shipment(
            entity.getId(),
            entity.getOrderId(),
            ShipmentStatus.valueOf(entity.getStatus()),
            entity.getCarrier(),
            entity.getTrackingNumber(),
            entity.getCreatedAt()
        );
    }
}
