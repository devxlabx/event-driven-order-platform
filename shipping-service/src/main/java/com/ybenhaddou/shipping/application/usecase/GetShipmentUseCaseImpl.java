package com.ybenhaddou.shipping.application.usecase;

import com.ybenhaddou.shipping.domain.model.Shipment;
import com.ybenhaddou.shipping.domain.port.in.GetShipmentUseCase;
import com.ybenhaddou.shipping.domain.port.out.ShipmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetShipmentUseCaseImpl implements GetShipmentUseCase {

    private final ShipmentRepository shipmentRepository;

    public GetShipmentUseCaseImpl(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    @Override
    public Optional<Shipment> findByOrderId(UUID orderId) {
        return shipmentRepository.findByOrderId(orderId);
    }

    @Override
    public Page<Shipment> findAll(Pageable pageable) {
        return shipmentRepository.findAll(pageable);
    }
}
