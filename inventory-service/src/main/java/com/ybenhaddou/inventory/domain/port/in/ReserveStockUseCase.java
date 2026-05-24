package com.ybenhaddou.inventory.domain.port.in;

import com.ybenhaddou.inventory.application.command.ReserveStockCommand;

/**
 * Port entrant : cas d'usage de réservation de stock.
 * <p>
 * Déclenché à la réception d'un événement {@code OrderCreatedEvent} depuis Kafka.
 * Tente de réserver le stock pour tous les articles de la commande.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
public interface ReserveStockUseCase {

    /**
     * Tente de réserver le stock pour une commande.
     * <p>
     * Publie {@code StockReservedEvent} si succès,
     * ou {@code StockReservationFailedEvent} si stock insuffisant.
     * </p>
     *
     * @param command commande de réservation contenant les articles et quantités
     */
    void reserverStock(ReserveStockCommand command);
}
