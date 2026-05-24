package com.ybenhaddou.inventory.infrastructure.persistence.adapter;

/**
 * Exception levée lorsqu'un article d'inventaire n'est pas trouvé.
 *
 * @author Yassim BEN HADDOU
 */
public class InventoryItemNotFoundException extends RuntimeException {

    public InventoryItemNotFoundException(String message) {
        super(message);
    }
}
