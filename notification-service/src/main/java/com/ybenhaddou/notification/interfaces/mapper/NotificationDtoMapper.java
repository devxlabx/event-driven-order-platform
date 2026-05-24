package com.ybenhaddou.notification.interfaces.mapper;

import com.ybenhaddou.notification.domain.model.Notification;
import com.ybenhaddou.notification.interfaces.dto.NotificationResponseDto;
import org.springframework.stereotype.Component;

/**
 * Mapper entre le modèle domaine Notification et le DTO de réponse REST.
 *
 * @author Yassim BEN HADDOU
 */
@Component
public class NotificationDtoMapper {

    /**
     * Convertit une notification domaine en DTO de réponse.
     *
     * @param notification la notification domaine
     * @return le DTO de réponse
     */
    public NotificationResponseDto versDto(Notification notification) {
        return new NotificationResponseDto(
                notification.getId(),
                notification.getOrderId(),
                notification.getChannel(),
                notification.getType(),
                notification.getPayload(),
                notification.getStatus(),
                notification.getCreatedAt()
        );
    }
}
