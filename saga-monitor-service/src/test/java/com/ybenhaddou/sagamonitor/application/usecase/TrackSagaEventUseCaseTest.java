package com.ybenhaddou.sagamonitor.application.usecase;

import com.ybenhaddou.sagamonitor.domain.model.SagaState;
import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;
import com.ybenhaddou.sagamonitor.domain.model.SagaStep;
import com.ybenhaddou.sagamonitor.domain.port.out.*;
import com.ybenhaddou.sagamonitor.domain.service.SagaTrackingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du cas d'usage TrackSagaEventUseCaseImpl.
 * <p>
 * Vérifie les scénarios de saga complète, saga échouée et idempotence.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TrackSagaEventUseCase - Tests unitaires")
class TrackSagaEventUseCaseTest {

    @Mock
    private SagaTrackingService sagaTrackingService;

    @Mock
    private SagaStateRepositoryPort sagaStateRepository;

    @Mock
    private SagaEventRepositoryPort sagaEventRepository;

    @Mock
    private SagaRedisRepositoryPort sagaRedisRepository;

    @Mock
    private ProcessedEventRepositoryPort processedEventRepository;

    @InjectMocks
    private TrackSagaEventUseCaseImpl useCase;

    private UUID orderId;
    private String eventId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        eventId = UUID.randomUUID().toString();
    }

    @Nested
    @DisplayName("Saga complète — scénario de succès")
    class SagaComplete {

        @Test
        @DisplayName("Doit créer une saga à la réception d'OrderCreatedEvent")
        void doitCreerSagaPourOrderCreated() {
            // Arrange
            SagaState nouvelleSaga = SagaState.demarrer(orderId);
            when(processedEventRepository.estDejaTraite(eventId)).thenReturn(false);
            when(sagaTrackingService.demarrerSaga(orderId)).thenReturn(nouvelleSaga);
            when(sagaStateRepository.sauvegarder(any())).thenReturn(nouvelleSaga);
            when(sagaEventRepository.sauvegarder(any())).thenReturn(null);

            // Act
            SagaState resultat = useCase.traiterEvenement(
                    orderId, "OrderCreatedEvent", eventId, "order-service", "{}");

            // Assert
            assertThat(resultat).isNotNull();
            assertThat(resultat.getOrderId()).isEqualTo(orderId);
            assertThat(resultat.getStatus()).isEqualTo(SagaStatus.IN_PROGRESS);
            assertThat(resultat.getCurrentStep()).isEqualTo(SagaStep.ORDER_CREATED);

            verify(sagaTrackingService, times(1)).demarrerSaga(orderId);
            verify(sagaStateRepository, times(1)).sauvegarder(any());
            verify(sagaRedisRepository, times(1)).sauvegarder(any());
            verify(sagaEventRepository, times(1)).sauvegarder(any());
            verify(processedEventRepository, times(1)).marquerCommeTraite(eventId, "OrderCreatedEvent");
        }

        @Test
        @DisplayName("Doit avancer la saga à l'étape STOCK_RESERVED")
        void doitAvancerSagaPourStockReserved() {
            // Arrange
            SagaState sagaEnCours = SagaState.demarrer(orderId);
            SagaState sagaAvancee = SagaState.demarrer(orderId);
            sagaAvancee.avancer(SagaStep.STOCK_RESERVED, "StockReservedEvent");

            when(processedEventRepository.estDejaTraite(eventId)).thenReturn(false);
            when(sagaRedisRepository.trouver(orderId)).thenReturn(Optional.of(sagaEnCours));
            when(sagaTrackingService.appliquerEvenement(sagaEnCours, "StockReservedEvent", "{}"))
                    .thenReturn(sagaAvancee);
            when(sagaStateRepository.sauvegarder(any())).thenReturn(sagaAvancee);
            when(sagaEventRepository.sauvegarder(any())).thenReturn(null);

            // Act
            SagaState resultat = useCase.traiterEvenement(
                    orderId, "StockReservedEvent", eventId, "inventory-service", "{}");

            // Assert
            assertThat(resultat.getCurrentStep()).isEqualTo(SagaStep.STOCK_RESERVED);
            verify(sagaTrackingService, times(1)).appliquerEvenement(sagaEnCours, "StockReservedEvent", "{}");
        }

        @Test
        @DisplayName("Doit compléter la saga à la réception d'OrderConfirmedEvent")
        void doitCompleterSagaPourOrderConfirmed() {
            // Arrange
            SagaState sagaEnCours = SagaState.demarrer(orderId);
            sagaEnCours.avancer(SagaStep.SHIPPING_CREATED, "ShippingCreatedEvent");

            SagaState sagaCompletee = SagaState.demarrer(orderId);
            sagaCompletee.completer("OrderConfirmedEvent");

            when(processedEventRepository.estDejaTraite(eventId)).thenReturn(false);
            when(sagaRedisRepository.trouver(orderId)).thenReturn(Optional.of(sagaEnCours));
            when(sagaTrackingService.appliquerEvenement(sagaEnCours, "OrderConfirmedEvent", "{}"))
                    .thenReturn(sagaCompletee);
            when(sagaStateRepository.sauvegarder(any())).thenReturn(sagaCompletee);
            when(sagaEventRepository.sauvegarder(any())).thenReturn(null);

            // Act
            SagaState resultat = useCase.traiterEvenement(
                    orderId, "OrderConfirmedEvent", eventId, "order-service", "{}");

            // Assert
            assertThat(resultat.getStatus()).isEqualTo(SagaStatus.COMPLETED);
            assertThat(resultat.getCurrentStep()).isEqualTo(SagaStep.CONFIRMED);
        }
    }

    @Nested
    @DisplayName("Saga échouée")
    class SagaEchouee {

        @Test
        @DisplayName("Doit marquer la saga FAILED lors d'un StockReservationFailedEvent")
        void doitEchouerSagaPourStockReservationFailed() {
            // Arrange
            SagaState sagaEnCours = SagaState.demarrer(orderId);
            SagaState sagaEchouee = SagaState.demarrer(orderId);
            sagaEchouee.echouer(SagaStep.STOCK_RESERVATION_FAILED, "StockReservationFailedEvent", "Stock insuffisant");

            String payload = "{\"reason\":\"Stock insuffisant\"}";
            when(processedEventRepository.estDejaTraite(eventId)).thenReturn(false);
            when(sagaRedisRepository.trouver(orderId)).thenReturn(Optional.of(sagaEnCours));
            when(sagaTrackingService.appliquerEvenement(sagaEnCours, "StockReservationFailedEvent", payload))
                    .thenReturn(sagaEchouee);
            when(sagaStateRepository.sauvegarder(any())).thenReturn(sagaEchouee);
            when(sagaEventRepository.sauvegarder(any())).thenReturn(null);

            // Act
            SagaState resultat = useCase.traiterEvenement(
                    orderId, "StockReservationFailedEvent", eventId, "inventory-service", payload);

            // Assert
            assertThat(resultat.getStatus()).isEqualTo(SagaStatus.FAILED);
            assertThat(resultat.getCurrentStep()).isEqualTo(SagaStep.STOCK_RESERVATION_FAILED);
            assertThat(resultat.getFailureReason()).isEqualTo("Stock insuffisant");
        }

        @Test
        @DisplayName("Doit marquer la saga FAILED lors d'un PaymentFailedEvent")
        void doitEchouerSagaPourPaymentFailed() {
            // Arrange
            SagaState sagaEnCours = SagaState.demarrer(orderId);
            sagaEnCours.avancer(SagaStep.STOCK_RESERVED, "StockReservedEvent");

            SagaState sagaEchouee = SagaState.demarrer(orderId);
            sagaEchouee.echouer(SagaStep.PAYMENT_FAILED, "PaymentFailedEvent", "Fonds insuffisants");

            String payload = "{\"reason\":\"Fonds insuffisants\"}";
            when(processedEventRepository.estDejaTraite(eventId)).thenReturn(false);
            when(sagaRedisRepository.trouver(orderId)).thenReturn(Optional.of(sagaEnCours));
            when(sagaTrackingService.appliquerEvenement(sagaEnCours, "PaymentFailedEvent", payload))
                    .thenReturn(sagaEchouee);
            when(sagaStateRepository.sauvegarder(any())).thenReturn(sagaEchouee);
            when(sagaEventRepository.sauvegarder(any())).thenReturn(null);

            // Act
            SagaState resultat = useCase.traiterEvenement(
                    orderId, "PaymentFailedEvent", eventId, "payment-service", payload);

            // Assert
            assertThat(resultat.getStatus()).isEqualTo(SagaStatus.FAILED);
            assertThat(resultat.getCurrentStep()).isEqualTo(SagaStep.PAYMENT_FAILED);
        }
    }

    @Nested
    @DisplayName("Idempotence")
    class Idempotence {

        @Test
        @DisplayName("Doit ignorer un événement déjà traité")
        void doitIgnorerEvenementDejaTraite() {
            // Arrange
            SagaState sagaExistante = SagaState.demarrer(orderId);
            when(processedEventRepository.estDejaTraite(eventId)).thenReturn(true);
            when(sagaStateRepository.trouverParOrderId(orderId)).thenReturn(Optional.of(sagaExistante));

            // Act
            SagaState resultat = useCase.traiterEvenement(
                    orderId, "OrderCreatedEvent", eventId, "order-service", "{}");

            // Assert
            assertThat(resultat).isNotNull();
            // Aucun traitement réel effectué
            verify(sagaTrackingService, never()).demarrerSaga(any());
            verify(sagaTrackingService, never()).appliquerEvenement(any(), any(), any());
            verify(sagaStateRepository, never()).sauvegarder(any());
            verify(sagaRedisRepository, never()).sauvegarder(any());
        }
    }

    @Nested
    @DisplayName("Timeline")
    class Timeline {

        @Test
        @DisplayName("Doit enregistrer l'événement dans la timeline à chaque traitement")
        void doitEnregistrerEvenementDansTimeline() {
            // Arrange
            SagaState nouvelleSaga = SagaState.demarrer(orderId);
            when(processedEventRepository.estDejaTraite(eventId)).thenReturn(false);
            when(sagaTrackingService.demarrerSaga(orderId)).thenReturn(nouvelleSaga);
            when(sagaStateRepository.sauvegarder(any())).thenReturn(nouvelleSaga);
            when(sagaEventRepository.sauvegarder(any())).thenReturn(null);

            // Act
            useCase.traiterEvenement(orderId, "OrderCreatedEvent", eventId, "order-service", "{\"total\":99.99}");

            // Assert — l'événement est bien enregistré dans la timeline
            verify(sagaEventRepository, times(1)).sauvegarder(argThat(event ->
                    event.getOrderId().equals(orderId) &&
                    event.getEventType().equals("OrderCreatedEvent") &&
                    event.getServiceName().equals("order-service")
            ));
        }
    }
}
