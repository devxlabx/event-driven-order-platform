package com.ybenhaddou.inventory.application.usecase;

import com.ybenhaddou.inventory.application.command.ReserveStockCommand;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * Tests d'idempotence du cas d'usage de réservation de stock.
 * <p>
 * Vérifie que le traitement du même événement Kafka deux fois
 * ne produit pas de double réservation ni de double publication.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Idempotence - ReserveStockUseCase")
class IdempotenceReserveStockTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private EventPublisher eventPublisher;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private InventoryRedisCache inventoryRedisCache;

    private ReserveStockUseCaseImpl reserveStockUseCase;

    @BeforeEach
    void setUp() {
        InventoryDomainService domainService = new InventoryDomainService();
        reserveStockUseCase = new ReserveStockUseCaseImpl(
                inventoryRepository,
                eventPublisher,
                processedEventRepository,
                domainService,
                inventoryRedisCache
        );
    }

    @Test
    @DisplayName("Premier traitement : doit réserver le stock normalement")
    void premierTraitement_doitReserverStock() {
        // GIVEN : événement non encore traité
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        InventoryItem item = new InventoryItem("PROD-001", "Laptop", 10);

        when(processedEventRepository.existeDejaTraite(eventId)).thenReturn(false);
        when(inventoryRepository.trouverParProductIds(List.of("PROD-001"))).thenReturn(List.of(item));
        when(inventoryRepository.sauvegarderTous(anyList())).thenAnswer(inv -> inv.getArgument(0));

        ReserveStockCommand command = new ReserveStockCommand(
                eventId, orderId, UUID.randomUUID(),
                List.of(new ReserveStockCommand.ArticleCommande("PROD-001", 3))
        );

        // WHEN
        reserveStockUseCase.reserverStock(command);

        // THEN : stock réservé et événement publié
        verify(inventoryRepository).sauvegarderTous(anyList());
        verify(eventPublisher).publierEvenement(any(), any(), any(), any());
        verify(processedEventRepository).marquerCommeTraite(eventId, "OrderCreatedEvent");
    }

    @Test
    @DisplayName("Deuxième traitement du même eventId : doit ignorer sans effet de bord")
    void deuxiemeTraitement_memEventId_doitIgnorer() {
        // GIVEN : même eventId déjà traité
        UUID eventId = UUID.randomUUID();

        when(processedEventRepository.existeDejaTraite(eventId)).thenReturn(true);

        ReserveStockCommand command = new ReserveStockCommand(
                eventId, UUID.randomUUID(), UUID.randomUUID(),
                List.of(new ReserveStockCommand.ArticleCommande("PROD-001", 3))
        );

        // WHEN : deuxième appel avec le même eventId
        reserveStockUseCase.reserverStock(command);

        // THEN : aucune interaction avec le repository ni le publisher
        verifyNoInteractions(inventoryRepository, eventPublisher, inventoryRedisCache);
        verify(processedEventRepository, never()).marquerCommeTraite(any(), any());
    }

    @Test
    @DisplayName("Traitement concurrent de deux eventIds différents : doit traiter les deux")
    void deuxEventIdsDifferents_doitTraiterLesDeuxIndependamment() {
        // GIVEN : deux commandes différentes avec des eventIds différents
        UUID eventId1 = UUID.randomUUID();
        UUID eventId2 = UUID.randomUUID();
        UUID orderId1 = UUID.randomUUID();
        UUID orderId2 = UUID.randomUUID();

        InventoryItem item1 = new InventoryItem("PROD-001", "Laptop", 20);
        InventoryItem item2 = new InventoryItem("PROD-001", "Laptop", 17);

        when(processedEventRepository.existeDejaTraite(eventId1)).thenReturn(false);
        when(processedEventRepository.existeDejaTraite(eventId2)).thenReturn(false);
        when(inventoryRepository.trouverParProductIds(List.of("PROD-001")))
                .thenReturn(List.of(item1))
                .thenReturn(List.of(item2));
        when(inventoryRepository.sauvegarderTous(anyList())).thenAnswer(inv -> inv.getArgument(0));

        ReserveStockCommand command1 = new ReserveStockCommand(
                eventId1, orderId1, UUID.randomUUID(),
                List.of(new ReserveStockCommand.ArticleCommande("PROD-001", 3))
        );
        ReserveStockCommand command2 = new ReserveStockCommand(
                eventId2, orderId2, UUID.randomUUID(),
                List.of(new ReserveStockCommand.ArticleCommande("PROD-001", 3))
        );

        // WHEN
        reserveStockUseCase.reserverStock(command1);
        reserveStockUseCase.reserverStock(command2);

        // THEN : les deux commandes traitées
        verify(inventoryRepository, times(2)).sauvegarderTous(anyList());
        verify(eventPublisher, times(2)).publierEvenement(any(), any(), any(), any());
        verify(processedEventRepository).marquerCommeTraite(eventId1, "OrderCreatedEvent");
        verify(processedEventRepository).marquerCommeTraite(eventId2, "OrderCreatedEvent");
    }
}
