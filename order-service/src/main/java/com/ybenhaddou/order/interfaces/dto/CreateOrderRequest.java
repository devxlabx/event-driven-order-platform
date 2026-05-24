package com.ybenhaddou.order.interfaces.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * DTO de requête pour la création d'une commande.
 *
 * @author Yassim BEN HADDOU
 */
public record CreateOrderRequest(

        @NotNull(message = "L'identifiant du client est obligatoire")
        UUID customerId,

        @NotEmpty(message = "La commande doit contenir au moins un article")
        @Valid
        List<OrderItemRequest> items,

        @NotNull(message = "La devise est obligatoire")
        @Pattern(regexp = "[A-Z]{3}", message = "La devise doit être un code ISO 4217 (ex: EUR, USD)")
        String currency

) {
    /**
     * DTO pour un article de commande.
     */
    public record OrderItemRequest(

            @NotNull(message = "L'identifiant du produit est obligatoire")
            String productId,

            @Positive(message = "La quantité doit être strictement positive")
            int quantity,

            @NotNull(message = "Le prix unitaire est obligatoire")
            @Positive(message = "Le prix unitaire doit être strictement positif")
            BigDecimal unitPrice
    ) {}
}
