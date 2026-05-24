package com.ybenhaddou.notification.infrastructure.kafka.producer;

import com.ybenhaddou.notification.domain.event.NotificationSentEvent;
import com.ybenhaddou.notification.domain.port.out.NotificationEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Producteur Kafka pour les événements de notification.
 * <p>
 * Publie les NotificationSentEvent sur le topic dédié.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class NotificationEventProducer implements NotificationEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.notification-sent}")
    private String notificationSentTopic;

    public NotificationEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publierNotificationSentEvent(NotificationSentEvent event) {
        log.info("[PRODUCER] Publication NotificationSentEvent - notificationId={} orderId={}",
                event.getNotificationId(), event.getAggregateId());

        kafkaTemplate.send(notificationSentTopic, event.getAggregateId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("[PRODUCER] Échec publication NotificationSentEvent - notificationId={} : {}",
                                event.getNotificationId(), ex.getMessage(), ex);
                    } else {
                        log.info("[PRODUCER] NotificationSentEvent publié avec succès - topic={} partition={} offset={}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
