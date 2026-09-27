package e_commerce.com.notification.service;

import e_commerce.com.common.enums.NotificationType;
import e_commerce.com.notification.dto.NotificationResponse;
import e_commerce.com.user.entity.User;

import java.util.List;

public interface NotificationService {

    void sendNotification(User user, String message, NotificationType type);

    List<NotificationResponse> getMyNotifications();

    List<NotificationResponse> getUnreadNotifications();

    void markAsRead(Long notificationId);

    void markAllAsRead();
}
