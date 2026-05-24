package com.ybenhaddou.payment.application.usecase;

import com.ybenhaddou.payment.domain.event.PaymentAuthorizedEvent;
import com.ybenhaddou.payment.domain.event.PaymentFailedEvent;
import com.ybenhaddou.payment.domain.model.Payment;
import com.ybenhaddou.payment.domain.model.PaymentResult;
import com.ybenhaddou.payment.domain.port.in.ProcessPaymentUseCase;
import com.ybenhaddou.payment.domain.port.out.PaymentEventPublisher;
import com.ybenhaddou.payment.domain.port.out.PaymentRepository;
import com.ybenhaddou.payment.domain.service.PaymentDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class ProcessPaymentUseCaseImpl implements ProcessPaymentUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentUseCaseImpl.class);

    private final PaymentDomainService paymentDomainService;
    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher eventPublisher;

    public ProcessPaymentUseCaseImpl(PaymentDomainService paymentDomainService,
                                     PaymentRepository paymentRepository,
                                     PaymentEventPublisher eventPublisher) {
        this.paymentDomainService = paymentDomainService;
        this.paymentRepository = paymentRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Payment processPayment(UUID orderId, BigDecimal amount, String currency,
                                   UUID correlationId, UUID causationId) {
        MDC.put("correlationId", correlationId.toString());

        log.info("Traitement du paiement pour la commande {} - Montant: {} {}", orderId, amount, currency);

        Payment payment = Payment.create(orderId, amount, currency);
        PaymentResult result = paymentDomainService.processPayment(orderId, amount, currency);

        if (result.authorized()) {
            payment.authorize();
            Payment savedPayment = paymentRepository.save(payment);

            PaymentAuthorizedEvent event = PaymentAuthorizedEvent.create(
                savedPayment.getId(), orderId, amount, currency, correlationId, causationId
            );
            eventPublisher.publish(event);

            log.info("Paiement autorisé pour la commande {}", orderId);
            return savedPayment;
        } else {
            payment.fail(result.failureReason());
            Payment savedPayment = paymentRepository.save(payment);

            PaymentFailedEvent event = PaymentFailedEvent.create(
                savedPayment.getId(), orderId, amount, currency, result.failureReason(),
                correlationId, causationId
            );
            eventPublisher.publish(event);

            log.warn("Paiement refusé pour la commande {} - Raison: {}", orderId, result.failureReason());
            return savedPayment;
        }
    }
}
