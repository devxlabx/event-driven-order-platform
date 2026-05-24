package com.ybenhaddou.payment.interfaces.rest;

import com.ybenhaddou.payment.domain.model.Payment;
import com.ybenhaddou.payment.domain.port.in.GetPaymentUseCase;
import com.ybenhaddou.payment.interfaces.dto.PaymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Paiements", description = "API de consultation des paiements")
public class PaymentController {

    private final GetPaymentUseCase getPaymentUseCase;

    public PaymentController(GetPaymentUseCase getPaymentUseCase) {
        this.getPaymentUseCase = getPaymentUseCase;
    }

    @GetMapping
    @Operation(summary = "Liste des paiements", description = "Retourne la liste paginée des paiements")
    public Page<PaymentResponse> getAllPayments(Pageable pageable) {
        return getPaymentUseCase.findAll(pageable).map(this::toResponse);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Paiement par commande", description = "Retourne le paiement associé à une commande")
    public ResponseEntity<PaymentResponse> getPaymentByOrderId(@PathVariable UUID orderId) {
        return getPaymentUseCase.findByOrderId(orderId)
            .map(this::toResponse)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
            payment.getId(),
            payment.getOrderId(),
            payment.getStatus().name(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getFailureReason(),
            payment.getCreatedAt()
        );
    }
}
