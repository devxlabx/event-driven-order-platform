package com.ybenhaddou.notification.application.usecase;

import com.ybenhaddou.notification.domain.event.NotificationSentEvent;
import com.ybenhaddou.notification.domain.model.*;
import com.ybenhaddou.notification.domain.port.out.NotificationEventPublisherPort;
import com.ybenhaddou.notification.domain.port.out.NotificationRepositoryPort;
import com.ybenhaddou.notification.domain.service.NotificationDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du cas d'usage SendNotificationUseCaseImpl.
 * <p>
 * Vérifie l'orchestration correcte : envoi domaine → persistance → publication événement.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SendNotificationUseCase - Tests unitaires")
class SendNotificationUseCaseTest {

    @Mock
    private NotificationDomainService notificationDomainService;

    @Mock
    private NotificationRepositoryPort notificationRepository;

    @Mock
    private NotificationEventPublisherPort eventPublisher;

    @InjectMocks
    private SendNotificationUseCaseImpl useCase;

    private UUID orderId;
    private String customerEmail;
    private String correlationId;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        customerEmail = "client@example.com";
        correlationId = UUID.randomUUID().toString();
    }

    @Test
    @DisplayName("Doit envoyer une notification de confirmation avec succès")
    void doitEnvoyerNotificationConfirmation() {
        // Arrange
        Notification notificationDomaine = new Notification(
                orderId, NotificationChannel.EMAIL, NotificationType.ORDER_CONFIRMED,
                "{\"sujet\":\"Commande confirmée\"}", NotificationStatus.SENT
        );
        Notification notificationPersistee = new Notification(
                orderId, NotificationChannel.EMAIL, NotificationType.ORDER_CONFIRMED,
                "{\"sujet\":\"Commande confirmée\"}", NotificationStatus.SENT
        );

        when(notificationDomainService.envoyerNotification(orderId, NotificationType.ORDER_CONFIRMED, customerEmail))
                .thenReturn(notificationDomaine);
        when(notificationRepository.sauvegarder(any())).thenReturn(notificationPersistee);

        // Act
        Notification resultat = useCase.envoyer(orderId, NotificationType.ORDER_CONFIRMED, customerEmail, correlationId);

        // Assert
        assertThat(resultat).isNotNull();
        assertThat(resultat.getOrderId()).isEqualTo(orderId);
        assertThat(resultat.getType()).isEqualTo(NotificationType.ORDER_CONFIRMED);
        assertThat(resultat.getStatus()).isEqualTo(NotificationStatus.SENT);

        verify(notificationDomainService, times(1))
                .envoyerNotification(orderId, NotificationType.ORDER_CONFIRMED, customerEmail);
        verify(notificationRepository, times(1)).sauvegarder(any());
        verify(eventPublisher, times(1)).publierNotificationSentEvent(any());
    }

    @Test
    @DisplayName("Doit envoyer une notification d'annulation avec succès")
    void doitEnvoyerNotificationAnnulation() {
        // Arrange
        Notification notificationDomaine = new Notification(
                orderId, NotificationChannel.EMAIL, NotificationType.ORDER_CANCELLED,
                "{\"sujet\":\"Commande annulée\"}", NotificationStatus.SENT
        );

        when(notificationDomainService.envoyerNotification(orderId, NotificationType.ORDER_CANCELLED, customerEmail))
                .thenReturn(notificationDomaine);
        when(notificationRepository.sauvegarder(any())).thenReturn(notificationDomaine);

        // Act
        Notification resultat = useCase.envoyer(orderId, NotificationType.ORDER_CANCELLED, customerEmail, correlationId);

        // Assert
        assertThat(resultat.getType()).isEqualTo(NotificationType.ORDER_CANCELLED);
        verify(eventPublisher, times(1)).publierNotificationSentEvent(any());
    }

    @Test
    @DisplayName("Doit publier un NotificationSentEvent avec les bonnes données")
    void doitPublierNotificationSentEventAvecBonnesDonnees() {
        // Arrange
        Notification notificationPersistee = new Notification(
                orderId, NotificationChannel.EMAIL, NotificationType.ORDER_CONFIRMED,
                "{}", NotificationStatus.SENT
        );

        when(notificationDomainService.envoyerNotification(any(), any(), any()))
                .thenReturn(notificationPersistee);
        when(notificationRepository.sauvegarder(any())).thenReturn(notificationPersistee);

        ArgumentCaptor<NotificationSentEvent> eventCaptor =
                ArgumentCaptor.forClass(NotificationSentEvent.class);

        // Act
        useCase.envoyer(orderId, NotificationType.ORDER_CONFIRMED, customerEmail, correlationId);

        // Assert
        verify(eventPublisher).publierNotificationSentEvent(eventCaptor.capture());
        NotificationSentEvent eventCapture = eventCaptor.getValue();

        assertThat(eventCapture.getAggregateId()).isEqualTo(orderId.toString());
        assertThat(eventCapture.getChannel()).isEqualTo(NotificationChannel.EMAIL);
        assertThat(eventCapture.getNotificationType()).isEqualTo(NotificationType.ORDER_CONFIRMED);
        assertThat(eventCapture.getCorrelationId()).isEqualTo(correlationId);
        assertThat(eventCapture.getEventType()).isEqualTo("NotificationSentEvent");
    }

    @Test
    @DisplayName("Doit appeler le service domaine avant la persistance")
    void doitAppelerServiceDomaineAvantPersistance() {
        // Arrange
        Notification notificationDomaine = new Notification(
                orderId, NotificationChannel.EMAIL, NotificationType.ORDER_CONFIRMED,
                "{}", NotificationStatus.SENT
        );

        when(notificationDomainService.envoyerNotification(any(), any(), any()))
                .thenReturn(notificationDomaine);
        when(notificationRepository.sauvegarder(any())).thenReturn(notificationDomaine);

        // Act
        useCase.envoyer(orderId, NotificationType.ORDER_CONFIRMED, customerEmail, correlationId);

        // Assert — ordre des appels
        var inOrder = inOrder(notificationDomainService, notificationRepository, eventPublisher);
        inOrder.verify(notificationDomainService).envoyerNotification(orderId, NotificationType.ORDER_CONFIRMED, customerEmail);
        inOrder.verify(notificationRepository).sauvegarder(any());
        inOrder.verify(eventPublisher).publierNotificationSentEvent(any());
    }
}
