package com.ybenhaddou.order.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Configuration des topics Kafka pour le service commandes.
 * <p>
 * Crée automatiquement les topics s'ils n'existent pas au démarrage.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic topicOrderCreated() {
        return TopicBuilder.name("order.created")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topicOrderConfirmed() {
        return TopicBuilder.name("order.confirmed")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topicOrderCancelled() {
        return TopicBuilder.name("order.cancelled")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
