package com.ybenhaddou.inventory.interfaces.rest;

import com.ybenhaddou.inventory.domain.model.InventoryItem;
import com.ybenhaddou.inventory.domain.port.in.GetInventoryUseCase;
import com.ybenhaddou.inventory.infrastructure.persistence.adapter.InventoryItemNotFoundException;
import com.ybenhaddou.inventory.interfaces.dto.InventoryItemDto;
import com.ybenhaddou.inventory.interfaces.mapper.InventoryItemMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la consultation et l'administration du stock.
 * <p>
 * Expose les endpoints :
 * <ul>
 *   <li>GET  /api/inventory         - liste tout le stock</li>
 *   <li>GET  /api/inventory/{id}    - détail d'un produit</li>
 *   <li>POST /api/inventory/seed    - initialise le stock de démonstration</li>
 * </ul>
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventaire", description = "API de gestion des stocks")
public class InventoryController {

    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);

    private final GetInventoryUseCase getInventoryUseCase;
    private final InventoryItemMapper inventoryItemMapper;

    public InventoryController(GetInventoryUseCase getInventoryUseCase,
                                InventoryItemMapper inventoryItemMapper) {
        this.getInventoryUseCase = getInventoryUseCase;
        this.inventoryItemMapper = inventoryItemMapper;
    }

    /**
     * Récupère la liste complète du stock.
     *
     * @return liste de tous les articles d'inventaire
     */
    @GetMapping
    @Operation(
            summary = "Lister tout le stock",
            description = "Retourne la liste complète des articles d'inventaire avec leurs quantités disponibles et réservées",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Liste du stock récupérée avec succès")
            }
    )
    public ResponseEntity<List<InventoryItemDto>> obtenirToutLeStock() {
        log.info("Requête GET /api/inventory - liste du stock");
        List<InventoryItem> items = getInventoryUseCase.obtenirToutLeStock();
        return ResponseEntity.ok(inventoryItemMapper.toDtoList(items));
    }

    /**
     * Récupère le stock d'un produit spécifique.
     *
     * @param productId identifiant du produit
     * @return article d'inventaire correspondant
     */
    @GetMapping("/{productId}")
    @Operation(
            summary = "Détail d'un produit",
            description = "Retourne les informations de stock pour un produit spécifique",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Produit trouvé"),
                    @ApiResponse(responseCode = "404", description = "Produit non trouvé dans l'inventaire")
            }
    )
    public ResponseEntity<InventoryItemDto> obtenirStockParProduit(
            @Parameter(description = "Identifiant du produit", example = "PROD-001")
            @PathVariable String productId) {
        log.info("Requête GET /api/inventory/{}", productId);
        InventoryItem item = getInventoryUseCase.obtenirStockParProduit(productId);
        return ResponseEntity.ok(inventoryItemMapper.toDto(item));
    }

    /**
     * Initialise le stock de démonstration.
     * <p>
     * Supprime le stock existant et crée 10 produits de démonstration.
     * Opération idempotente.
     * </p>
     *
     * @return liste des articles créés
     */
    @PostMapping("/seed")
    @Operation(
            summary = "Initialiser le stock de démonstration",
            description = "Réinitialise le stock avec un jeu de données de démonstration (10 produits)",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Stock de démonstration initialisé avec succès")
            }
    )
    public ResponseEntity<List<InventoryItemDto>> initialiserStockDemo() {
        log.info("Requête POST /api/inventory/seed - initialisation du stock de démo");
        List<InventoryItem> items = getInventoryUseCase.initialiserStockDemo();
        return ResponseEntity.ok(inventoryItemMapper.toDtoList(items));
    }

    /**
     * Gestion des erreurs : produit non trouvé.
     *
     * @param ex exception levée
     * @return réponse 404
     */
    @ExceptionHandler(InventoryItemNotFoundException.class)
    public ResponseEntity<ErrorResponse> gererProduitNonTrouve(InventoryItemNotFoundException ex) {
        log.warn("Produit non trouvé : {}", ex.getMessage());
        return ResponseEntity.notFound().build();
    }

    /**
     * Enveloppe de réponse pour les erreurs.
     *
     * @param erreur message d'erreur
     */
    public record ErrorResponse(String erreur) {
    }
}
