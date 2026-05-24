package com.ybenhaddou.payment.domain.service;

import com.ybenhaddou.payment.domain.model.PaymentResult;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentDomainService {

    private final double failureRate;

    public PaymentDomainService(double failureRate) {
        this.failureRate = failureRate;
    }

    public PaymentResult processPayment(UUID orderId, BigDecimal amount, String currency) {
        if (Math.random() < failureRate) {
            return PaymentResult.failed("Paiement refusé par la banque - Fonds insuffisants");
        }
        return PaymentResult.authorized();
    }
}
