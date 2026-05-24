package com.ybenhaddou.order.interfaces;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ybenhaddou.order.application.usecase.CreateOrderUseCaseImpl;
import com.ybenhaddou.order.application.usecase.GetOrderUseCaseImpl;
import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.model.OrderItem;
import com.ybenhaddou.order.domain.model.OrderStatus;
import com.ybenhaddou.order.infrastructure.persistence.adapter.OrderNotFoundException;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaOutboxEventRepository;
import com.ybenhaddou.order.interfaces.dto.CreateOrderRequest;
import com.ybenhaddou.order.interfaces.mapper.OrderMapper;
import com.ybenhaddou.order.interfaces.rest.GlobalExceptionHandler;
import com.ybenhaddou.order.interfaces.rest.OrderController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration de la couche REST du contrôleur de commandes.
 * Utilise MockMvc pour simuler les requêtes HTTP sans démarrer un serveur réel.
 *
 * @author Yassim BEN HADDOU
 */
@WebMvcTest(OrderController.class)
@Import({GlobalExceptionHandler.class, OrderMapper.class})
@DisplayName("OrderController - Tests REST")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateOrderUseCaseImpl createOrderUseCase;

    @MockBean
    private GetOrderUseCaseImpl getOrderUseCase;

    @MockBean
    private JpaOutboxEventRepository outboxEventRepository;

    private Order orderFixture;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        orderFixture = creerOrderFixture(orderId);
    }

    @Test
    @WithMockUser(roles = "API_CLIENT")
    @DisplayName("POST /api/orders - Doit créer une commande et retourner 201")
    void creerCommande_avecRequeteValide_doitRetourner201() throws Exception {
        // Arrange
        CreateOrderRequest request = new CreateOrderRequest(
                UUID.randomUUID(),
                List.of(new CreateOrderRequest.OrderItemRequest("PROD-001", 2, BigDecimal.valueOf(29.99))),
                "EUR"
        );

        when(createOrderUseCase.creerCommande(any())).thenReturn(orderFixture);

        // Act & Assert
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    @WithMockUser(roles = "API_CLIENT")
    @DisplayName("POST /api/orders - Doit retourner 400 si la requête est invalide")
    void creerCommande_avecRequeteInvalide_doitRetourner400() throws Exception {
        // Arrange : requête sans articles
        String requeteInvalide = """
                {
                    "customerId": "550e8400-e29b-41d4-a716-446655440000",
                    "items": [],
                    "currency": "EUR"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requeteInvalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erreur de validation"));
    }

    @Test
    @WithMockUser(roles = "API_CLIENT")
    @DisplayName("GET /api/orders/{id} - Doit retourner la commande si elle existe")
    void obtenirCommande_commandeExistante_doitRetourner200() throws Exception {
        // Arrange
        when(getOrderUseCase.obtenirCommande(orderId)).thenReturn(orderFixture);

        // Act & Assert
        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    @WithMockUser(roles = "API_CLIENT")
    @DisplayName("GET /api/orders/{id} - Doit retourner 404 si la commande est introuvable")
    void obtenirCommande_commandeInexistante_doitRetourner404() throws Exception {
        // Arrange
        UUID idInexistant = UUID.randomUUID();
        when(getOrderUseCase.obtenirCommande(idInexistant))
                .thenThrow(new OrderNotFoundException("Commande introuvable : " + idInexistant));

        // Act & Assert
        mockMvc.perform(get("/api/orders/{id}", idInexistant))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Commande introuvable"));
    }

    @Test
    @DisplayName("GET /api/orders/{id} - Doit retourner 401 sans authentification")
    void obtenirCommande_sansAuthentification_doitRetourner401() throws Exception {
        mockMvc.perform(get("/api/orders/{id}", orderId))
                .andExpect(status().isUnauthorized());
    }

    // --- Méthodes utilitaires ---

    private Order creerOrderFixture(UUID id) {
        Order order = new Order();
        order.setId(id);
        order.setCustomerId(UUID.randomUUID());
        order.setStatus(OrderStatus.CREATED);
        order.setItems(List.of(new OrderItem("PROD-001", 2, BigDecimal.valueOf(29.99))));
        order.setTotalAmount(BigDecimal.valueOf(59.98));
        order.setCurrency("EUR");
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        return order;
    }
}
