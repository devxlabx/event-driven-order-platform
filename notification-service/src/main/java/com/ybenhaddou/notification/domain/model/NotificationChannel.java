package com.ybenhaddou.notification.domain.model;

/**
 * Canal de diffusion d'une notification.
 *
 * @author Yassim BEN HADDOU
 */
public enum NotificationChannel {

    /** Notification par courrier électronique */
    EMAIL,

    /** Notification par SMS */
    SMS,

    /** Notification push mobile */
    PUSH
}
