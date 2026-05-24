package com.ybenhaddou.shipping.domain.port.in;

import com.ybenhaddou.shipping.domain.model.Shipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface GetShipmentUseCase {
    Optional<Shipment> findByOrderId(UUID orderId);
    Page<Shipment> findAll(Pageable pageable);
}
