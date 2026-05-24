package com.ybenhaddou.shipping.infrastructure.kafka.producer;

import com.ybenhaddou.shipping.domain.event.ShippingCreatedEvent;
import com.ybenhaddou.shipping.domain.port.out.ShippingEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaShippingEventPublisher implements ShippingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaShippingEventPublisher.class);
    private static final String TOPIC = "shipping.events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaShippingEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(ShippingCreatedEvent event) {
        log.info("Publication ShippingCreatedEvent pour commande {}", event.aggregateId());
        kafkaTemplate.send(TOPIC, event.aggregateId().toString(), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Échec publication ShippingCreatedEvent: {}", ex.getMessage());
                } else {
                    log.debug("ShippingCreatedEvent publié avec succès");
                }
            });
    }
}
