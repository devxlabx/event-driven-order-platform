package com.ybenhaddou.sagamonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service de monitoring des sagas.
 * <p>
 * Ce service observe et reconstruit l'état global de chaque saga de commande
 * en consommant tous les événements majeurs de la plateforme.
 * Il utilise Redis pour l'état temps réel et PostgreSQL pour l'historique.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@SpringBootApplication
public class SagaMonitorServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SagaMonitorServiceApplication.class, args);
    }
}
