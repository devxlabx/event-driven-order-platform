package com.ybenhaddou.payment.infrastructure.persistence.adapter;

import com.ybenhaddou.payment.domain.model.Payment;
import com.ybenhaddou.payment.domain.model.PaymentStatus;
import com.ybenhaddou.payment.domain.port.out.PaymentRepository;
import com.ybenhaddou.payment.infrastructure.persistence.entity.PaymentEntity;
import com.ybenhaddou.payment.infrastructure.persistence.repository.JpaPaymentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final JpaPaymentRepository jpaRepository;

    public PaymentRepositoryAdapter(JpaPaymentRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentEntity entity = toEntity(payment);
        PaymentEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Payment> findByOrderId(UUID orderId) {
        return jpaRepository.findByOrderId(orderId).map(this::toDomain);
    }

    @Override
    public Page<Payment> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::toDomain);
    }

    private PaymentEntity toEntity(Payment payment) {
        return new PaymentEntity(
            payment.getId(),
            payment.getOrderId(),
            payment.getStatus().name(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getFailureReason(),
            payment.getCreatedAt()
        );
    }

    private Payment toDomain(PaymentEntity entity) {
        return new Payment(
            entity.getId(),
            entity.getOrderId(),
            PaymentStatus.valueOf(entity.getStatus()),
            entity.getAmount(),
            entity.getCurrency(),
            entity.getFailureReason(),
            entity.getCreatedAt()
        );
    }
}
