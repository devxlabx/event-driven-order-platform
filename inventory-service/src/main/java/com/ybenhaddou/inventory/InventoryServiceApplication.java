package com.ybenhaddou.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Point d'entrée du service de gestion des stocks (inventory-service).
 * <p>
 * Ce service est responsable de :
 * <ul>
 *   <li>La gestion des stocks disponibles et réservés par produit</li>
 *   <li>La réservation atomique du stock lors de la création d'une commande</li>
 *   <li>La libération du stock en cas d'échec de paiement ou d'annulation</li>
 *   <li>La mise en cache Redis des niveaux de stock (TTL 5 minutes)</li>
 * </ul>
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@SpringBootApplication
@EnableCaching
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }
}
