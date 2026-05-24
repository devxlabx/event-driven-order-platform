package com.ybenhaddou.notification.interfaces.rest;

import com.ybenhaddou.notification.domain.model.Notification;
import com.ybenhaddou.notification.domain.port.in.GetNotificationsUseCase;
import com.ybenhaddou.notification.interfaces.dto.NotificationResponseDto;
import com.ybenhaddou.notification.interfaces.dto.PagedResponseDto;
import com.ybenhaddou.notification.interfaces.mapper.NotificationDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Contrôleur REST pour la consultation des notifications.
 * <p>
 * Expose les endpoints de lecture du journal des notifications envoyées.
 * Requiert l'en-tête {@code X-API-Key} pour l'authentification.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "API de consultation du journal des notifications")
public class NotificationController {

    private final GetNotificationsUseCase getNotificationsUseCase;
    private final NotificationDtoMapper mapper;

    public NotificationController(GetNotificationsUseCase getNotificationsUseCase,
                                   NotificationDtoMapper mapper) {
        this.getNotificationsUseCase = getNotificationsUseCase;
        this.mapper = mapper;
    }

    /**
     * Récupère la liste paginée de toutes les notifications.
     *
     * @param page   numéro de page (défaut : 0)
     * @param taille nombre d'éléments par page (défaut : 20)
     * @return page de notifications
     */
    @GetMapping
    @Operation(summary = "Lister les notifications", description = "Retourne la liste paginée de toutes les notifications")
    public ResponseEntity<PagedResponseDto<NotificationResponseDto>> listerNotifications(
            @Parameter(description = "Numéro de page (commence à 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Nombre d'éléments par page")
            @RequestParam(defaultValue = "20") int taille) {

        Pageable pageable = PageRequest.of(page, taille, Sort.by("createdAt").descending());
        Page<Notification> pageNotifications = getNotificationsUseCase.obtenirToutesLesNotifications(pageable);

        List<NotificationResponseDto> contenu = pageNotifications.getContent()
                .stream()
                .map(mapper::versDto)
                .toList();

        PagedResponseDto<NotificationResponseDto> reponse = new PagedResponseDto<>(
                contenu,
                pageNotifications.getNumber(),
                pageNotifications.getSize(),
                pageNotifications.getTotalElements(),
                pageNotifications.getTotalPages(),
                pageNotifications.isLast()
        );

        return ResponseEntity.ok(reponse);
    }

    /**
     * Récupère toutes les notifications d'une commande spécifique.
     *
     * @param orderId identifiant de la commande
     * @return liste des notifications de la commande
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "Notifications par commande", description = "Retourne toutes les notifications associées à une commande")
    public ResponseEntity<List<NotificationResponseDto>> obtenirParCommande(
            @Parameter(description = "Identifiant UUID de la commande")
            @PathVariable UUID orderId) {

        List<NotificationResponseDto> notifications = getNotificationsUseCase.obtenirParCommande(orderId)
                .stream()
                .map(mapper::versDto)
                .toList();

        return ResponseEntity.ok(notifications);
    }
}
