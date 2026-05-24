package com.ybenhaddou.notification.domain.port.in;

import com.ybenhaddou.notification.domain.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Port d'entrée (use case) pour la consultation des notifications.
 *
 * @author Yassim BEN HADDOU
 */
public interface GetNotificationsUseCase {

    /**
     * Récupère toutes les notifications de façon paginée.
     *
     * @param pageable paramètres de pagination
     * @return page de notifications
     */
    Page<Notification> obtenirToutesLesNotifications(Pageable pageable);

    /**
     * Récupère toutes les notifications associées à une commande.
     *
     * @param orderId identifiant de la commande
     * @return liste des notifications de la commande
     */
    List<Notification> obtenirParCommande(UUID orderId);
}
