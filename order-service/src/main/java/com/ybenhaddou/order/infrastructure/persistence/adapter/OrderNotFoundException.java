package com.ybenhaddou.order.infrastructure.persistence.adapter;

/**
 * Exception levée lorsqu'une commande est introuvable en base de données.
 *
 * @author Yassim BEN HADDOU
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
