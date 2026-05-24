package com.ybenhaddou.notification.infrastructure.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Compteurs Micrometer pour l'observabilité du service de notification.
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class NotificationMetrics {

    private final Counter notificationsEnvoyees;
    private final Counter notificationsEchouees;
    private final Counter evenementsIgnoresIdempotence;

    public NotificationMetrics(MeterRegistry registry) {
        this.notificationsEnvoyees = Counter.builder("notification.envoyees.total")
                .description("Nombre total de notifications envoyées avec succès")
                .register(registry);

        this.notificationsEchouees = Counter.builder("notification.echouees.total")
                .description("Nombre total de notifications en échec")
                .register(registry);

        this.evenementsIgnoresIdempotence = Counter.builder("notification.evenements.ignores.idempotence")
                .description("Nombre d'événements ignorés pour cause d'idempotence")
                .register(registry);
    }

    public void incrementerNotificationsEnvoyees() {
        notificationsEnvoyees.increment();
    }

    public void incrementerNotificationsEchouees() {
        notificationsEchouees.increment();
    }

    public void incrementerEvenementsIgnores() {
        evenementsIgnoresIdempotence.increment();
    }
}
