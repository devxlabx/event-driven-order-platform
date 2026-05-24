package com.ybenhaddou.inventory.application.usecase;

import com.ybenhaddou.inventory.application.command.ReserveStockCommand;
import com.ybenhaddou.inventory.domain.event.StockReservationFailedEvent;
import com.ybenhaddou.inventory.domain.event.StockReservedEvent;
import com.ybenhaddou.inventory.domain.model.InventoryItem;
import com.ybenhaddou.inventory.domain.port.out.EventPublisher;
import com.ybenhaddou.inventory.domain.port.out.InventoryRepository;
import com.ybenhaddou.inventory.domain.port.out.ProcessedEventRepository;
import com.ybenhaddou.inventory.domain.service.InventoryDomainService;
import com.ybenhaddou.inventory.infrastructure.redis.InventoryRedisCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du cas d'usage de réservation de stock.
 * <p>
 * Vérifie les scénarios :
 * <ul>
 *   <li>Réservation réussie avec stock suffisant</li>
 *   <li>Échec de réservation avec stock insuffisant</li>
 *   <li>Idempotence : événement déjà traité ignoré</li>
 *   <li>Produit inexistant en stock</li>
 * </ul>
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReserveStockUseCase - Tests unitaires")
class ReserveStockUseCaseTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private InventoryRedisCache inventoryRedisCache;

    private InventoryDomainService inventoryDomainService;
    private ReserveStockUseCaseImpl reserveStockUseCase;

    @BeforeEach
    void setUp() {
        // Le service de domaine est instancié directement (pas de mock nécessaire)
        inventoryDomainService = new InventoryDomainService();
        reserveStockUseCase = new ReserveStockUseCaseImpl(
                inventoryRepository,
                eventPublisher,
                processedEventRepository,
                inventoryDomainService,
                inventoryRedisCache
        );
    }

    // =======================================================================
    // Scénario 1 : Réservation réussie
    // =======================================================================

    @Test
    @DisplayName("Doit réserver le stock et publier StockReservedEvent quand le stock est suffisant")
    void doitReserverStockEtPublierStockReservedEvent_quandStockSuffisant() {
        // GIVEN : un article en stock avec 50 unités disponibles
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        InventoryItem itemEnStock = new InventoryItem("PROD-001", "Laptop Pro 15\"", 50);

        when(processedEventRepository.existeDejaTraite(eventId)).thenReturn(false);
        when(inventoryRepository.trouverParProductIds(List.of("PROD-001")))
                .thenReturn(List.of(itemEnStock));
        when(inventoryRepository.sauvegarderTous(anyList())).thenAnswer(inv -> inv.getArgument(0));

        ReserveStockCommand command = new ReserveStockCommand(
                eventId, orderId, customerId,
                List.of(new ReserveStockCommand.ArticleCommande("PROD-001", 5))
        );

        // WHEN
        reserveStockUseCase.reserverStock(command);

        // THEN : le stock est bien réservé
        assertThat(itemEnStock.getAvailableQuantity()).isEqualTo(45);
        assertThat(itemEnStock.getReservedQuantity()).isEqualTo(5);

        // L'événement de succès est publié
        ArgumentCaptor<Object> payloadCaptor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publierEvenement(
                eq(orderId),
                eq(StockReservedEvent.EVENT_TYPE),
                eq(StockReservedEvent.EVENT_VERSION),
                payloadCaptor.capture()
        );
        StockReservedEvent evenement = (StockReservedEvent) payloadCaptor.getValue();
        assertThat(evenement.orderId()).isEqualTo(orderId);
        assertThat(evenement.lignesReservees()).hasSize(1);
        assertThat(evenement.lignesReservees().get(0).productId()).isEqualTo("PROD-001");
        assertThat(evenement.lignesReservees().get(0).quantite()).isEqualTo(5);

        // L'événement est marqué comme traité
        verify(processedEventRepository).marquerCommeTraite(eventId, "OrderCreatedEvent");

        // Le cache Redis est invalidé
        verify(inventoryRedisCache).invaliderCache("PROD-001");
    }

    // =======================================================================
    // Scénario 2 : Stock insuffisant
    // =======================================================================

    @Test
    @DisplayName("Doit publier StockReservationFailedEvent quand le stock est insuffisant")
    void doitPublierEchecEvent_quandStockInsuffisant() {
        // GIVEN : un article avec seulement 3 unités disponibles
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        InventoryItem itemEnStock = new InventoryItem("PROD-001", "Laptop Pro 15\"", 3);

        when(processedEventRepository.existeDejaTraite(eventId)).thenReturn(false);
        when(inventoryRepository.trouverParProductIds(List.of("PROD-001")))
                .thenReturn(List.of(itemEnStock));

        ReserveStockCommand command = new ReserveStockCommand(
                eventId, orderId, customerId,
                List.of(new ReserveStockCommand.ArticleCommande("PROD-001", 10))
        );

        // WHEN
        reserveStockUseCase.reserverStock(command);

        // THEN : aucune modification du stock
        assertThat(itemEnStock.getAvailableQuantity()).isEqualTo(3);
        assertThat(itemEnStock.getReservedQuantity()).isEqualTo(0);

        // L'événement d'échec est publié
        ArgumentCaptor<Object> payloadCaptor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publierEvenement(
                eq(orderId),
                eq(StockReservationFailedEvent.EVENT_TYPE),
                eq(StockReservationFailedEvent.EVENT_VERSION),
                payloadCaptor.capture()
        );
        StockReservationFailedEvent echecEvent = (StockReservationFailedEvent) payloadCaptor.getValue();
        assertThat(echecEvent.orderId()).isEqualTo(orderId);
        assertThat(echecEvent.productIdManquant()).isEqualTo("PROD-001");

        // L'événement est quand même marqué comme traité (pour éviter les re-traitements)
        verify(processedEventRepository).marquerCommeTraite(eventId, "OrderCreatedEvent");

        // Pas de modification en base ni d'invalidation de cache
        verify(inventoryRepository, never()).sauvegarderTous(anyList());
        verify(inventoryRedisCache, never()).invaliderCache(anyString());
    }

    // =======================================================================
    // Scénario 3 : Idempotence
    // =======================================================================

    @Test
    @DisplayName("Doit ignorer l'événement si déjà traité (idempotence)")
    void doitIgnorerEvenement_siDejaTraite() {
        // GIVEN : événement déjà traité
        UUID eventId = UUID.randomUUID();
        when(processedEventRepository.existeDejaTraite(eventId)).thenReturn(true);

        ReserveStockCommand command = new ReserveStockCommand(
                eventId, UUID.randomUUID(), UUID.randomUUID(),
                List.of(new ReserveStockCommand.ArticleCommande("PROD-001", 5))
        );

        // WHEN
        reserveStockUseCase.reserverStock(command);

        // THEN : aucune action effectuée
        verify(inventoryRepository, never()).trouverParProductIds(anyList());
        verify(inventoryRepository, never()).sauvegarderTous(anyList());
        verify(eventPublisher, never()).publierEvenement(any(), any(), any(), any());
        verify(inventoryRedisCache, never()).invaliderCache(anyString());
    }

    // =======================================================================
    // Scénario 4 : Produit inexistant
    // =======================================================================

    @Test
    @DisplayName("Doit publier StockReservationFailedEvent quand le produit est inconnu")
    void doitPublierEchecEvent_quandProduitInconnu() {
        // GIVEN : le produit n'existe pas en stock
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        when(processedEventRepository.existeDejaTraite(eventId)).thenReturn(false);
        // Aucun article retourné pour ce productId
        when(inventoryRepository.trouverParProductIds(List.of("PROD-999")))
                .thenReturn(List.of());

        ReserveStockCommand command = new ReserveStockCommand(
                eventId, orderId, customerId,
                List.of(new ReserveStockCommand.ArticleCommande("PROD-999", 1))
        );

        // WHEN
        reserveStockUseCase.reserverStock(command);

        // THEN : événement d'échec publié
        verify(eventPublisher).publierEvenement(
                eq(orderId),
                eq(StockReservationFailedEvent.EVENT_TYPE),
                any(), any()
        );

        // Pas de persistance ni d'invalidation de cache
        verify(inventoryRepository, never()).sauvegarderTous(anyList());
    }
}
