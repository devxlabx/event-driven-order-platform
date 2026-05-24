package com.ybenhaddou.order.domain.model;

import com.ybenhaddou.order.domain.event.OrderCancelledEvent;
import com.ybenhaddou.order.domain.event.OrderConfirmedEvent;
import com.ybenhaddou.order.domain.event.OrderCreatedEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Agrégat racine représentant une commande.
 * <p>
 * Encapsule la logique métier et les règles d'invariants de la commande.
 * Les événements de domaine sont accumulés dans une liste et doivent être
 * collectés par la couche application après chaque opération.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public class Order {

    private UUID id;
    private UUID customerId;
    private OrderStatus status;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
    private String currency;
    private Instant createdAt;
    private Instant updatedAt;

    // Événements de domaine accumulés (non persistés)
    private final List<Object> domainEvents = new ArrayList<>();

    private Order() {
    }

    /**
     * Crée une nouvelle commande et génère un {@link OrderCreatedEvent}.
     *
     * @param customerId identifiant du client
     * @param items      liste des articles commandés
     * @param currency   devise de la commande (ex: EUR, USD)
     * @return nouvelle instance d'Order
     */
    public static Order creer(UUID customerId, List<OrderItem> items, String currency) {
        if (customerId == null) {
            throw new IllegalArgumentException("L'identifiant du client est obligatoire");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La commande doit contenir au moins un article");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("La devise est obligatoire");
        }

        Order order = new Order();
        order.id = UUID.randomUUID();
        order.customerId = customerId;
        order.status = OrderStatus.CREATED;
        order.items = new ArrayList<>(items);
        order.currency = currency;
        order.totalAmount = calculerMontantTotal(items);
        order.createdAt = Instant.now();
        order.updatedAt = order.createdAt;

        // Publication de l'événement de création
        order.domainEvents.add(new OrderCreatedEvent(
                order.id,
                order.customerId,
                order.items,
                order.totalAmount,
                order.currency
        ));

        return order;
    }

    /**
     * Marque la commande avec le statut donné après validation des transitions.
     *
     * @param nouveauStatut nouveau statut à appliquer
     */
    public void changerStatut(OrderStatus nouveauStatut) {
        validerTransition(this.status, nouveauStatut);
        this.status = nouveauStatut;
        this.updatedAt = Instant.now();

        // Publication des événements selon le nouveau statut
        switch (nouveauStatut) {
            case CONFIRMED -> domainEvents.add(new OrderConfirmedEvent(this.id, this.customerId, this.totalAmount, this.currency));
            case CANCELLED -> domainEvents.add(new OrderCancelledEvent(this.id, this.customerId, "Annulation suite à un échec dans la saga"));
            default -> { /* Pas d'événement publié pour les autres transitions */ }
        }
    }

    /**
     * Valide que la transition de statut est autorisée.
     */
    private void validerTransition(OrderStatus actuel, OrderStatus suivant) {
        boolean transitionValide = switch (actuel) {
            case CREATED -> suivant == OrderStatus.STOCK_RESERVED || suivant == OrderStatus.STOCK_REJECTED || suivant == OrderStatus.CANCELLED;
            case STOCK_RESERVED -> suivant == OrderStatus.PAYMENT_AUTHORIZED || suivant == OrderStatus.PAYMENT_FAILED || suivant == OrderStatus.CANCELLED;
            case PAYMENT_AUTHORIZED -> suivant == OrderStatus.SHIPPING_CREATED || suivant == OrderStatus.CANCELLED;
            case SHIPPING_CREATED -> suivant == OrderStatus.CONFIRMED || suivant == OrderStatus.CANCELLED;
            case STOCK_REJECTED, PAYMENT_FAILED -> suivant == OrderStatus.CANCELLED;
            default -> false;
        };

        if (!transitionValide) {
            throw new IllegalStateException(
                    String.format("Transition de statut invalide : %s → %s", actuel, suivant)
            );
        }
    }

    /**
     * Collecte et vide la liste des événements de domaine accumulés.
     *
     * @return liste immuable des événements générés
     */
    public List<Object> collecterEvenements() {
        List<Object> evenements = new ArrayList<>(this.domainEvents);
        this.domainEvents.clear();
        return Collections.unmodifiableList(evenements);
    }

    private static BigDecimal calculerMontantTotal(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Getters
    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public OrderStatus getStatus() { return status; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    // Setters pour reconstruction par JPA/Mapper
    public void setId(UUID id) { this.id = id; }
    public void setCustomerId(UUID customerId) { this.customerId = customerId; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public void setItems(List<OrderItem> items) { this.items = items != null ? new ArrayList<>(items) : new ArrayList<>(); }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
