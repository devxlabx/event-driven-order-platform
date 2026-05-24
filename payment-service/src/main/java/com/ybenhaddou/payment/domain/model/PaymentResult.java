package com.ybenhaddou.payment.domain.model;

public record PaymentResult(boolean authorized, String failureReason) {

    public static PaymentResult authorized() {
        return new PaymentResult(true, null);
    }

    public static PaymentResult failed(String reason) {
        return new PaymentResult(false, reason);
    }
}
