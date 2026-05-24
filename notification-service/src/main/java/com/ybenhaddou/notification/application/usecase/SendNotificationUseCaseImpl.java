package com.ybenhaddou.notification.application.usecase;

import com.ybenhaddou.notification.domain.event.NotificationSentEvent;
import com.ybenhaddou.notification.domain.model.Notification;
import com.ybenhaddou.notification.domain.model.NotificationType;
import com.ybenhaddou.notification.domain.port.in.SendNotificationUseCase;
import com.ybenhaddou.notification.domain.port.out.NotificationEventPublisherPort;
import com.ybenhaddou.notification.domain.port.out.NotificationRepositoryPort;
import com.ybenhaddou.notification.domain.service.NotificationDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implémentation du cas d'usage d'envoi de notification.
 * <p>
 * Orchestre : simulation envoi → persistance → publication événement.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Service
public class SendNotificationUseCaseImpl implements SendNotificationUseCase {

    private static final Logger log = LoggerFactory.getLogger(SendNotificationUseCaseImpl.class);

    private final NotificationDomainService notificationDomainService;
    private final NotificationRepositoryPort notificationRepository;
    private final NotificationEventPublisherPort eventPublisher;

    public SendNotificationUseCaseImpl(NotificationDomainService notificationDomainService,
                                        NotificationRepositoryPort notificationRepository,
                                        NotificationEventPublisherPort eventPublisher) {
        this.notificationDomainService = notificationDomainService;
        this.notificationRepository = notificationRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Notification envoyer(UUID orderId, NotificationType type, String customerEmail, String correlationId) {
        log.info("[USE_CASE] Déclenchement envoi notification - orderId={} type={}", orderId, type);

        // 1. Délégation au service domaine pour la logique métier
        Notification notification = notificationDomainService.envoyerNotification(orderId, type, customerEmail);

        // 2. Persistance de la notification
        Notification notificationSauvegardee = notificationRepository.sauvegarder(notification);
        log.info("[USE_CASE] Notification persistée - id={}", notificationSauvegardee.getId());

        // 3. Publication de l'événement de confirmation
        NotificationSentEvent event = new NotificationSentEvent(
                notificationSauvegardee.getId().toString(),
                orderId.toString(),
                notificationSauvegardee.getChannel(),
                notificationSauvegardee.getType(),
                correlationId
        );
        eventPublisher.publierNotificationSentEvent(event);
        log.info("[USE_CASE] NotificationSentEvent publié - notificationId={}", notificationSauvegardee.getId());

        return notificationSauvegardee;
    }
}
