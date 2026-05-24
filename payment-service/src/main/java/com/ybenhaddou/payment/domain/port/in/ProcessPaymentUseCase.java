package com.ybenhaddou.payment.domain.port.in;

import com.ybenhaddou.payment.domain.model.Payment;

import java.math.BigDecimal;
import java.util.UUID;

public interface ProcessPaymentUseCase {
    Payment processPayment(UUID orderId, BigDecimal amount, String currency, UUID correlationId, UUID causationId);
}
