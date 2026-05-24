package com.ybenhaddou.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Point d'entrée du service de gestion des commandes.
 * <p>
 * Ce service implémente le pattern Outbox pour garantir la cohérence
 * entre la base de données et Kafka via une publication atomique des événements.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@SpringBootApplication
@EnableScheduling
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
