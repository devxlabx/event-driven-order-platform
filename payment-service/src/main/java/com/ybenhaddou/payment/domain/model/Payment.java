package com.ybenhaddou.payment.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Payment {
    private final UUID id;
    private final UUID orderId;
    private PaymentStatus status;
    private final BigDecimal amount;
    private final String currency;
    private String failureReason;
    private final Instant createdAt;

    public Payment(UUID id, UUID orderId, PaymentStatus status, BigDecimal amount,
                   String currency, String failureReason, Instant createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.status = status;
        this.amount = amount;
        this.currency = currency;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
    }

    public static Payment create(UUID orderId, BigDecimal amount, String currency) {
        return new Payment(
            UUID.randomUUID(),
            orderId,
            PaymentStatus.PENDING,
            amount,
            currency,
            null,
            Instant.now()
        );
    }

    public void authorize() {
        this.status = PaymentStatus.AUTHORIZED;
    }

    public void fail(String reason) {
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason;
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public PaymentStatus getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
}
