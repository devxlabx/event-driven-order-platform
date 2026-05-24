package com.ybenhaddou.sagamonitor.interfaces.rest;

import com.ybenhaddou.sagamonitor.domain.model.SagaStatus;
import com.ybenhaddou.sagamonitor.domain.port.in.GetSagaUseCase;
import com.ybenhaddou.sagamonitor.interfaces.dto.SagaEventResponseDto;
import com.ybenhaddou.sagamonitor.interfaces.dto.SagaStateResponseDto;
import com.ybenhaddou.sagamonitor.interfaces.mapper.SagaDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Contrôleur REST pour la consultation des sagas.
 * <p>
 * Expose les endpoints de monitoring des transactions distribuées (sagas).
 * Requiert l'en-tête {@code X-API-Key} pour l'authentification.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@RestController
@RequestMapping("/api/sagas")
@Tag(name = "Sagas", description = "API de monitoring des sagas de commande")
public class SagaController {

    private final GetSagaUseCase getSagaUseCase;
    private final SagaDtoMapper mapper;

    public SagaController(GetSagaUseCase getSagaUseCase, SagaDtoMapper mapper) {
        this.getSagaUseCase = getSagaUseCase;
        this.mapper = mapper;
    }

    /**
     * Récupère la liste de toutes les sagas, avec filtre optionnel par statut.
     *
     * @param status filtre optionnel : IN_PROGRESS, COMPLETED, FAILED
     * @return liste des états de saga
     */
    @GetMapping
    @Operation(
            summary = "Lister les sagas",
            description = "Retourne la liste de toutes les sagas, filtrable par statut"
    )
    public ResponseEntity<List<SagaStateResponseDto>> listerSagas(
            @Parameter(description = "Filtre par statut : IN_PROGRESS, COMPLETED, FAILED")
            @RequestParam(required = false) SagaStatus status) {

        List<SagaStateResponseDto> sagas = getSagaUseCase.obtenirToutesSagas(status)
                .stream()
                .map(mapper::versSagaStateDto)
                .toList();

        return ResponseEntity.ok(sagas);
    }

    /**
     * Récupère l'état courant d'une saga identifiée par son orderId.
     *
     * @param orderId identifiant UUID de la commande
     * @return l'état courant de la saga ou 404 si introuvable
     */
    @GetMapping("/{orderId}")
    @Operation(
            summary = "État courant d'une saga",
            description = "Retourne l'état courant d'une saga — accès Redis en priorité, PostgreSQL en fallback"
    )
    public ResponseEntity<SagaStateResponseDto> obtenirSaga(
            @Parameter(description = "Identifiant UUID de la commande")
            @PathVariable UUID orderId) {

        return getSagaUseCase.obtenirSaga(orderId)
                .map(mapper::versSagaStateDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupère la chronologie complète des événements d'une saga.
     *
     * @param orderId identifiant UUID de la commande
     * @return liste chronologique des événements de la saga
     */
    @GetMapping("/{orderId}/timeline")
    @Operation(
            summary = "Timeline d'une saga",
            description = "Retourne la chronologie complète des événements traités pour une commande"
    )
    public ResponseEntity<List<SagaEventResponseDto>> obtenirTimeline(
            @Parameter(description = "Identifiant UUID de la commande")
            @PathVariable UUID orderId) {

        List<SagaEventResponseDto> timeline = getSagaUseCase.obtenirTimeline(orderId)
                .stream()
                .map(mapper::versSagaEventDto)
                .toList();

        return ResponseEntity.ok(timeline);
    }
}
