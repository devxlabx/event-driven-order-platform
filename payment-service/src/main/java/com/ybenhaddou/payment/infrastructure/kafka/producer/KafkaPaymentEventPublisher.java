package com.ybenhaddou.payment.infrastructure.kafka.producer;

import com.ybenhaddou.payment.domain.event.PaymentAuthorizedEvent;
import com.ybenhaddou.payment.domain.event.PaymentFailedEvent;
import com.ybenhaddou.payment.domain.port.out.PaymentEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaPaymentEventPublisher implements PaymentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaPaymentEventPublisher.class);
    private static final String TOPIC = "payment.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaPaymentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(PaymentAuthorizedEvent event) {
        log.info("Publication PaymentAuthorizedEvent pour commande {}", event.aggregateId());
        kafkaTemplate.send(TOPIC, event.aggregateId().toString(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Échec publication PaymentAuthorizedEvent: {}", ex.getMessage());
                } else {
                    log.debug("PaymentAuthorizedEvent publié avec succès");
                }
            });
    }

    @Override
    public void publish(PaymentFailedEvent event) {
        log.info("Publication PaymentFailedEvent pour commande {}", event.aggregateId());
        kafkaTemplate.send(TOPIC, event.aggregateId().toString(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Échec publication PaymentFailedEvent: {}", ex.getMessage());
                } else {
                    log.debug("PaymentFailedEvent publié avec succès");
                }
            });
    }
}
