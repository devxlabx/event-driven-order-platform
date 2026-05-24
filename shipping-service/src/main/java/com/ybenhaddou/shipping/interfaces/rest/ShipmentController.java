package com.ybenhaddou.shipping.interfaces.rest;

import com.ybenhaddou.shipping.domain.model.Shipment;
import com.ybenhaddou.shipping.domain.port.in.GetShipmentUseCase;
import com.ybenhaddou.shipping.interfaces.dto.ShipmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/shipments")
@Tag(name = "Expéditions", description = "API de consultation des expéditions")
public class ShipmentController {

    private final GetShipmentUseCase getShipmentUseCase;

    public ShipmentController(GetShipmentUseCase getShipmentUseCase) {
        this.getShipmentUseCase = getShipmentUseCase;
    }

    @GetMapping
    @Operation(summary = "Liste des expéditions", description = "Retourne la liste paginée des expéditions")
    public Page<ShipmentResponse> getAllShipments(Pageable pageable) {
        return getShipmentUseCase.findAll(pageable).map(this::toResponse);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Expédition par commande", description = "Retourne l'expédition associée à une commande")
    public ResponseEntity<ShipmentResponse> getShipmentByOrderId(@PathVariable UUID orderId) {
        return getShipmentUseCase.findByOrderId(orderId)
            .map(this::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    private ShipmentResponse toResponse(Shipment shipment) {
        return new ShipmentResponse(
            shipment.getId(),
            shipment.getOrderId(),
            shipment.getStatus().name(),
            shipment.getCarrier(),
            shipment.getTrackingNumber(),
            shipment.getCreatedAt()
        );
    }
}
