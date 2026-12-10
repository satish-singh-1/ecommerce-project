package e_commerce.com.notification;

import e_commerce.com.common.enums.NotificationType;
import e_commerce.com.common.enums.Role;
import e_commerce.com.notification.entity.Notification;
import e_commerce.com.notification.repository.NotificationRepository;
import e_commerce.com.notification.service.NotificationServiceImpl;
import e_commerce.com.user.entity.User;
import e_commerce.com.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService Unit Tests")
class NotificationServiceImplTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User user;
    private User otherUser;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("john@example.com", null)
        );
        user = User.builder().id(1L).email("john@example.com").role(Role.ROLE_USER).build();
        otherUser = User.builder().id(2L).email("alice@example.com").role(Role.ROLE_USER).build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("markAsRead() - should mark notification as read for owner")
    void markAsRead_Owner_MarksRead() {
        Notification notification = Notification.builder()
                .id(1L)
                .user(user)
                .message("Order placed")
                .type(NotificationType.ORDER_PLACED)
                .isRead(false)
                .build();

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(user));
        given(notificationRepository.findById(1L)).willReturn(Optional.of(notification));

        notificationService.markAsRead(1L);

        assertThat(notification.getIsRead()).isTrue();
        then(notificationRepository).should().save(notification);
    }

    @Test
    @DisplayName("markAsRead() - should deny non-owner")
    void markAsRead_NonOwner_ThrowsAccessDenied() {
        Notification notification = Notification.builder()
                .id(1L)
                .user(otherUser)
                .message("Order placed")
                .type(NotificationType.ORDER_PLACED)
                .isRead(false)
                .build();

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(user));
        given(notificationRepository.findById(1L)).willReturn(Optional.of(notification));

        assertThatThrownBy(() -> notificationService.markAsRead(1L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
