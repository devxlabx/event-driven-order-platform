package com.ybenhaddou.sagamonitor.domain.service;

import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;
import com.ybenhaddou.sagamonitor.domain.model.SagaStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service domaine responsable de la logique de transition des sagas.
 * <p>
 * Applique les règles métier de transition d'état en fonction
 * des événements reçus de la plateforme.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class SagaTrackingService {

    private static final Logger log = LoggerFactory.getLogger(SagaTrackingService.class);

    /**
     * Crée une nouvelle saga lors de la réception d'un OrderCreatedEvent.
     *
     * @param orderId identifiant de la commande
     * @return nouvelle saga en IN_PROGRESS
     */
    public SagaState demarrerSaga(UUID orderId) {
        SagaState saga = SagaState.demarrer(orderId);
        log.info("[DOMAINE] Démarrage saga - orderId={} statut={}", orderId, saga.getStatus());
        return saga;
    }

    /**
     * Met à jour l'état d'une saga existante en fonction du type d'événement.
     *
     * @param saga      l'état courant de la saga
     * @param eventType le type d'événement reçu
     * @param payload   données de l'événement pour extraire les informations d'échec
     * @return l'état mis à jour
     */
    public SagaState appliquerEvenement(SagaState saga, String eventType, String payload) {
        log.info("[DOMAINE] Application événement {} sur saga {} - statut courant={}",
                eventType, saga.getOrderId(), saga.getStatus());

        // Ignorer les événements si la saga est déjà terminée
        if (saga.getStatus() != SagaStatus.IN_PROGRESS) {
            log.warn("[DOMAINE] Événement {} ignoré — saga {} déjà terminée avec statut={}",
                    eventType, saga.getOrderId(), saga.getStatus());
            return saga;
        }

        switch (eventType) {
            case "StockReservedEvent" ->
                    saga.avancer(SagaStep.STOCK_RESERVED, eventType);

            case "StockReservationFailedEvent" ->
                    saga.echouer(SagaStep.STOCK_RESERVATION_FAILED, eventType,
                            extraireRaison(payload, "Réservation de stock échouée"));

            case "PaymentAuthorizedEvent" ->
                    saga.avancer(SagaStep.PAYMENT_AUTHORIZED, eventType);

            case "PaymentFailedEvent" ->
                    saga.echouer(SagaStep.PAYMENT_FAILED, eventType,
                            extraireRaison(payload, "Paiement échoué"));

            case "ShippingCreatedEvent" ->
                    saga.avancer(SagaStep.SHIPPING_CREATED, eventType);

            case "OrderConfirmedEvent" ->
                    saga.completer(eventType);

            case "OrderCancelledEvent" ->
                    saga.echouer(SagaStep.CONFIRMED, eventType,
                            extraireRaison(payload, "Commande annulée"));

            default ->
                    log.warn("[DOMAINE] Type d'événement inconnu ignoré : {}", eventType);
        }

        log.info("[DOMAINE] Saga mise à jour - orderId={} etape={} statut={}",
                saga.getOrderId(), saga.getCurrentStep(), saga.getStatus());

        return saga;
    }

    /**
     * Extrait la raison d'échec depuis le payload JSON (extraction simplifiée).
     *
     * @param payload       données JSON de l'événement
     * @param raisonDefaut  raison par défaut si non trouvée dans le payload
     * @return la raison d'échec
     */
    private String extraireRaison(String payload, String raisonDefaut) {
        if (payload == null) {
            return raisonDefaut;
        }
        // Extraction simplifiée du champ "reason" ou "raison"
        if (payload.contains("\"reason\"")) {
            try {
                int debut = payload.indexOf("\"reason\"") + 10;
                int fin = payload.indexOf("\"", debut);
                return payload.substring(debut, fin);
            } catch (Exception e) {
                return raisonDefaut;
            }
        }
        return raisonDefaut;
    }
}
