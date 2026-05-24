package com.ybenhaddou.notification.application.usecase;

import com.ybenhaddou.notification.domain.model.Notification;
import com.ybenhaddou.notification.domain.port.in.GetNotificationsUseCase;
import com.ybenhaddou.notification.domain.port.out.NotificationRepositoryPort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implémentation du cas d'usage de consultation des notifications.
 *
 * @author Yassim BEN HADDOU
 */
@Service
@Transactional(readOnly = true)
public class GetNotificationsUseCaseImpl implements GetNotificationsUseCase {

    private final NotificationRepositoryPort notificationRepository;

    public GetNotificationsUseCaseImpl(NotificationRepositoryPort notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Page<Notification> obtenirToutesLesNotifications(Pageable pageable) {
        return notificationRepository.trouverTout(pageable);
    }

    @Override
    public List<Notification> obtenirParCommande(UUID orderId) {
        return notificationRepository.trouverParOrderId(orderId);
    }
}
