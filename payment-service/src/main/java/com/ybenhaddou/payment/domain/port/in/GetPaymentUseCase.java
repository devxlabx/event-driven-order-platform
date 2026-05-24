package com.ybenhaddou.payment.domain.port.in;

import com.ybenhaddou.payment.domain.model.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface GetPaymentUseCase {
    Optional<Payment> findByOrderId(UUID orderId);
    Page<Payment> findAll(Pageable pageable);
}
