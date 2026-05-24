package com.ybenhaddou.sagamonitor.infrastructure.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Compteurs Micrometer pour l'observabilité du service de monitoring des sagas.
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class SagaMetrics {

    private final Counter sagasDemarrees;
    private final Counter sagasCompletees;
    private final Counter sagasEchouees;
    private final Counter evenementsTraites;
    private final AtomicInteger sagasEnCours;

    public SagaMetrics(MeterRegistry registry) {
        this.sagasDemarrees = Counter.builder("saga.demarrees.total")
                .description("Nombre total de sagas démarrées")
                .register(registry);

        this.sagasCompletees = Counter.builder("saga.completees.total")
                .description("Nombre total de sagas complétées avec succès")
                .register(registry);

        this.sagasEchouees = Counter.builder("saga.echouees.total")
                .description("Nombre total de sagas ayant échoué")
                .register(registry);

        this.evenementsTraites = Counter.builder("saga.evenements.traites.total")
                .description("Nombre total d'événements traités par le moniteur")
                .register(registry);

        this.sagasEnCours = new AtomicInteger(0);
        Gauge.builder("saga.en_cours", sagasEnCours, AtomicInteger::get)
                .description("Nombre de sagas actuellement en cours")
                .register(registry);
    }

    public void incrementerSagasDemarrees() {
        sagasDemarrees.increment();
        sagasEnCours.incrementAndGet();
    }

    public void incrementerSagasCompletees() {
        sagasCompletees.increment();
        sagasEnCours.decrementAndGet();
    }

    public void incrementerSagasEchouees() {
        sagasEchouees.increment();
        sagasEnCours.decrementAndGet();
    }

    public void incrementerEvenementsTraites() {
        evenementsTraites.increment();
    }
}
