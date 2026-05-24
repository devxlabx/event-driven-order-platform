package com.ybenhaddou.notification.infrastructure.persistence.adapter;

import com.ybenhaddou.notification.domain.model.Notification;
import com.ybenhaddou.notification.domain.port.out.NotificationRepositoryPort;
import com.ybenhaddou.notification.infrastructure.persistence.entity.NotificationEntity;
import com.ybenhaddou.notification.infrastructure.persistence.repository.NotificationJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Adaptateur de persistance pour les notifications.
 * <p>
 * Implémente le port de sortie en utilisant Spring Data JPA.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class NotificationPersistenceAdapter implements NotificationRepositoryPort {

    private final NotificationJpaRepository jpaRepository;

    public NotificationPersistenceAdapter(NotificationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Notification sauvegarder(Notification notification) {
        NotificationEntity entity = versEntite(notification);
        NotificationEntity entiteSauvegardee = jpaRepository.save(entity);
        return versDomaine(entiteSauvegardee);
    }

    @Override
    public Page<Notification> trouverTout(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(this::versDomaine);
    }

    @Override
    public List<Notification> trouverParOrderId(UUID orderId) {
        return jpaRepository.findByOrderIdOrderByCreatedAtDesc(orderId)
                .stream()
                .map(this::versDomaine)
                .toList();
    }

    // ---- Mappings manuels entité ↔ domaine ----

    private NotificationEntity versEntite(Notification notification) {
        NotificationEntity entity = new NotificationEntity();
        entity.setId(notification.getId());
        entity.setOrderId(notification.getOrderId());
        entity.setChannel(notification.getChannel());
        entity.setType(notification.getType());
        entity.setPayload(notification.getPayload());
        entity.setStatus(notification.getStatus());
        entity.setCreatedAt(notification.getCreatedAt());
        return entity;
    }

    private Notification versDomaine(NotificationEntity entity) {
        Notification notification = new Notification();
        notification.setId(entity.getId());
        notification.setOrderId(entity.getOrderId());
        notification.setChannel(entity.getChannel());
        notification.setType(entity.getType());
        notification.setPayload(entity.getPayload());
        notification.setStatus(entity.getStatus());
        notification.setCreatedAt(entity.getCreatedAt());
        return notification;
    }
}
