package com.ybenhaddou.sagamonitor.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Agrégat domaine représentant l'état courant d'une saga de commande.
 * <p>
 * Stocké en Redis pour un accès temps réel et en PostgreSQL pour l'historique.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public class SagaState {

    /** Identifiant de la commande (clé primaire) */
    private UUID orderId;

    /** Étape courante de la saga */
    private SagaStep currentStep;

    /** Statut global de la saga */
    private SagaStatus status;

    /** Type du dernier événement traité */
    private String lastEventType;

    /** Raison de l'échec si status = FAILED */
    private String failureReason;

    /** Date et heure de démarrage */
    private Instant startedAt;

    /** Date et heure de completion (null si encore en cours) */
    private Instant completedAt;

    public SagaState() {
    }

    /**
     * Crée un nouvel état de saga au démarrage d'une commande.
     *
     * @param orderId identifiant de la commande
     * @return nouvelle saga en IN_PROGRESS à l'étape ORDER_CREATED
     */
    public static SagaState demarrer(UUID orderId) {
        SagaState saga = new SagaState();
        saga.orderId = orderId;
        saga.currentStep = SagaStep.ORDER_CREATED;
        saga.status = SagaStatus.IN_PROGRESS;
        saga.lastEventType = "OrderCreatedEvent";
        saga.startedAt = Instant.now();
        return saga;
    }

    /**
     * Avance la saga à une nouvelle étape.
     *
     * @param etape     nouvelle étape
     * @param typeEvent type de l'événement déclencheur
     */
    public void avancer(SagaStep etape, String typeEvent) {
        this.currentStep = etape;
        this.lastEventType = typeEvent;
    }

    /**
     * Marque la saga comme terminée avec succès.
     *
     * @param typeEvent type de l'événement de completion
     */
    public void completer(String typeEvent) {
        this.status = SagaStatus.COMPLETED;
        this.currentStep = SagaStep.CONFIRMED;
        this.lastEventType = typeEvent;
        this.completedAt = Instant.now();
    }

    /**
     * Marque la saga comme échouée.
     *
     * @param etapeEchec   étape où l'échec s'est produit
     * @param typeEvent    type de l'événement d'échec
     * @param raisonEchec  description de l'échec
     */
    public void echouer(SagaStep etapeEchec, String typeEvent, String raisonEchec) {
        this.status = SagaStatus.FAILED;
        this.currentStep = etapeEchec;
        this.lastEventType = typeEvent;
        this.failureReason = raisonEchec;
        this.completedAt = Instant.now();
    }

    // ---- Getters et Setters ----

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public SagaStep getCurrentStep() {
        return currentStep;
    }

    public void setCurrentStep(SagaStep currentStep) {
        this.currentStep = currentStep;
    }

    public SagaStatus getStatus() {
        return status;
    }

    public void setStatus(SagaStatus status) {
        this.status = status;
    }

    public String getLastEventType() {
        return lastEventType;
    }

    public void setLastEventType(String lastEventType) {
        this.lastEventType = lastEventType;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public String toString() {
        return "SagaState{" +
                "orderId=" + orderId +
                ", currentStep=" + currentStep +
                ", status=" + status +
                ", lastEventType='" + lastEventType + '\'' +
                '}';
    }
}
