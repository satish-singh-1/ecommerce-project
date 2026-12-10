package e_commerce.com.notification.service;

import e_commerce.com.common.enums.NotificationType;
import e_commerce.com.notification.dto.NotificationResponse;
import e_commerce.com.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NotificationService {

    void sendNotification(User user, String message, NotificationType type);

    Page<NotificationResponse> getMyNotifications(Pageable pageable);

    List<NotificationResponse> getUnreadNotifications();

    void markAsRead(Long notificationId);

    void markAllAsRead();
}
