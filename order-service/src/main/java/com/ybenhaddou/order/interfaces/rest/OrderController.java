package com.ybenhaddou.order.interfaces.rest;

import com.ybenhaddou.order.domain.model.Order;
import com.ybenhaddou.order.domain.port.in.CreateOrderUseCase;
import com.ybenhaddou.order.domain.port.in.GetOrderUseCase;
import com.ybenhaddou.order.infrastructure.persistence.repository.JpaOutboxEventRepository;
import com.ybenhaddou.order.interfaces.dto.CreateOrderRequest;
import com.ybenhaddou.order.interfaces.dto.EventResponse;
import com.ybenhaddou.order.interfaces.dto.OrderResponse;
import com.ybenhaddou.order.interfaces.mapper.OrderMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Contrôleur REST exposant les opérations sur les commandes.
 *
 * @author Yassim BEN HADDOU
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Commandes", description = "API de gestion des commandes")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final JpaOutboxEventRepository outboxEventRepository;
    private final OrderMapper orderMapper;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                           GetOrderUseCase getOrderUseCase,
                           JpaOutboxEventRepository outboxEventRepository,
                           OrderMapper orderMapper) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.outboxEventRepository = outboxEventRepository;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une commande", description = "Crée une nouvelle commande et déclenche la saga")
    public ResponseEntity<OrderResponse> creerCommande(@Valid @RequestBody CreateOrderRequest request) {
        Order order = createOrderUseCase.creerCommande(orderMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(orderMapper.toResponse(order));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une commande", description = "Récupère le détail d'une commande par son identifiant")
    public ResponseEntity<OrderResponse> obtenirCommande(@PathVariable UUID id) {
        Order order = getOrderUseCase.obtenirCommande(id);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "Historique des événements", description = "Récupère l'historique des événements liés à une commande")
    public ResponseEntity<List<EventResponse>> obtenirEvenementsCommande(@PathVariable UUID id) {
        // Vérification que la commande existe
        getOrderUseCase.obtenirCommande(id);

        List<EventResponse> evenements = outboxEventRepository
                .findByAggregateIdOrderByCreatedAtAsc(id)
                .stream()
                .map(orderMapper::toEventResponse)
                .toList();

        return ResponseEntity.ok(evenements);
    }

    @GetMapping
    @Operation(summary = "Lister les commandes", description = "Récupère la liste paginée de toutes les commandes")
    public ResponseEntity<Page<OrderResponse>> listerCommandes(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        Page<OrderResponse> commandes = getOrderUseCase.listerCommandes(pageable)
                .map(orderMapper::toResponse);
        return ResponseEntity.ok(commandes);
    }
}
