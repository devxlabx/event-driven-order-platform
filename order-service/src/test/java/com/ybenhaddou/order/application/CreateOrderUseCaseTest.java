package com.ybenhaddou.order.application;

import com.ybenhaddou.order.application.command.CreateOrderCommand;
import com.ybenhaddou.order.application.usecase.CreateOrderUseCaseImpl;
import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.model.OrderStatus;
import com.ybenhaddou.order.domain.port.out.EventPublisher;
import com.ybenhaddou.order.domain.port.out.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du cas d'usage de création de commande.
 *
 * @author Yassim BEN HADDOU
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateOrderUseCase")
class CreateOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EventPublisher eventPublisher;

    private CreateOrderUseCaseImpl createOrderUseCase;

    @BeforeEach
    void setUp() {
        createOrderUseCase = new CreateOrderUseCaseImpl(orderRepository, eventPublisher);
    }

    @Test
    @DisplayName("Doit créer une commande valide et publier un événement OrderCreatedEvent")
    void creerCommande_avecDonneesValides_doitCreerEtPublierEvenement() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        CreateOrderCommand command = new CreateOrderCommand(
                customerId,
                List.of(
                        new CreateOrderCommand.ItemCommand("PROD-001", 2, BigDecimal.valueOf(29.99)),
                        new CreateOrderCommand.ItemCommand("PROD-002", 1, BigDecimal.valueOf(49.99))
                ),
                "EUR"
        );

        // Simulation : le repository retourne la commande telle quelle
        when(orderRepository.sauvegarder(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Order resultat = createOrderUseCase.creerCommande(command);

        // Assert - vérification de la commande créée
        assertThat(resultat).isNotNull();
        assertThat(resultat.getId()).isNotNull();
        assertThat(resultat.getCustomerId()).isEqualTo(customerId);
        assertThat(resultat.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(resultat.getCurrency()).isEqualTo("EUR");
        assertThat(resultat.getItems()).hasSize(2);

        // Vérification du montant total : (2 × 29.99) + (1 × 49.99) = 109.97
        assertThat(resultat.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(109.97));

        // Vérification de la publication de l'événement dans l'outbox
        verify(eventPublisher, times(1)).publierEvenement(
                eq(resultat.getId()),
                eq("OrderCreatedEvent"),
                eq("1.0"),
                any()
        );
    }

    @Test
    @DisplayName("Doit échouer si la liste d'articles est vide")
    void creerCommande_avecListeArticlesVide_doitLeverException() {
        // Arrange
        CreateOrderCommand command = new CreateOrderCommand(
                UUID.randomUUID(),
                List.of(),
                "EUR"
        );

        // Act & Assert
        assertThatThrownBy(() -> createOrderUseCase.creerCommande(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("au moins un article");

        verifyNoInteractions(orderRepository, eventPublisher);
    }

    @Test
    @DisplayName("Doit échouer si le customerId est null")
    void creerCommande_avecCustomerIdNull_doitLeverException() {
        // Arrange
        CreateOrderCommand command = new CreateOrderCommand(
                null,
                List.of(new CreateOrderCommand.ItemCommand("PROD-001", 1, BigDecimal.valueOf(10.0))),
                "EUR"
        );

        // Act & Assert
        assertThatThrownBy(() -> createOrderUseCase.creerCommande(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("client");

        verifyNoInteractions(orderRepository, eventPublisher);
    }

    @Test
    @DisplayName("Doit persister la commande avant de publier l'événement")
    void creerCommande_doitPersisterAvantPublier() {
        // Arrange
        CreateOrderCommand command = new CreateOrderCommand(
                UUID.randomUUID(),
                List.of(new CreateOrderCommand.ItemCommand("PROD-001", 1, BigDecimal.valueOf(10.0))),
                "USD"
        );

        when(orderRepository.sauvegarder(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        createOrderUseCase.creerCommande(command);

        // Assert : vérification de l'ordre des appels
        var inOrder = inOrder(orderRepository, eventPublisher);
        inOrder.verify(orderRepository).sauvegarder(any(Order.class));
        inOrder.verify(eventPublisher).publierEvenement(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Doit calculer correctement le montant total de la commande")
    void creerCommande_doitCalculerMontantTotalCorrectement() {
        // Arrange
        CreateOrderCommand command = new CreateOrderCommand(
                UUID.randomUUID(),
                List.of(
                        new CreateOrderCommand.ItemCommand("PROD-001", 3, BigDecimal.valueOf(10.00)),
                        new CreateOrderCommand.ItemCommand("PROD-002", 2, BigDecimal.valueOf(15.50)),
                        new CreateOrderCommand.ItemCommand("PROD-003", 1, BigDecimal.valueOf(5.00))
                ),
                "EUR"
        );

        when(orderRepository.sauvegarder(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Order resultat = createOrderUseCase.creerCommande(command);

        // Assert : (3×10) + (2×15.50) + (1×5) = 30 + 31 + 5 = 66
        assertThat(resultat.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(66.00));
    }
}
