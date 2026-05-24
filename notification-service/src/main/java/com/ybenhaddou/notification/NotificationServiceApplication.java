package com.ybenhaddou.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service de notification.
 * <p>
 * Ce service consomme les événements finaux de la saga (OrderConfirmedEvent, OrderCancelledEvent)
 * et simule l'envoi de notifications aux clients via log structuré.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
