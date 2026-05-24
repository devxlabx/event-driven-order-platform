package com.ybenhaddou.payment.interfaces.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
    UUID id,
    UUID orderId,
    String status,
    BigDecimal amount,
    String currency,
    String failureReason,
    Instant createdAt
) {}
