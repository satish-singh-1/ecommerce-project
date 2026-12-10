package e_commerce.com.payment;

import e_commerce.com.common.enums.NotificationType;
import e_commerce.com.common.enums.OrderStatus;
import e_commerce.com.common.enums.PaymentMethod;
import e_commerce.com.common.enums.PaymentStatus;
import e_commerce.com.common.enums.Role;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.notification.service.NotificationService;
import e_commerce.com.order.entity.Order;
import e_commerce.com.order.repository.OrderRepository;
import e_commerce.com.payment.dto.PaymentRequest;
import e_commerce.com.payment.dto.PaymentResponse;
import e_commerce.com.payment.entity.Payment;
import e_commerce.com.payment.repository.PaymentRepository;
import e_commerce.com.payment.service.PaymentServiceImpl;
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

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService Unit Tests")
class PaymentServiceImplTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private UserRepository userRepository;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private User owner;
    private User otherUser;
    private Order order;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("john@example.com", null)
        );

        owner = User.builder().id(1L).email("john@example.com").role(Role.ROLE_USER).build();
        otherUser = User.builder().id(2L).email("alice@example.com").role(Role.ROLE_USER).build();

        order = Order.builder()
                .id(10L)
                .orderNumber("ORD-10")
                .user(owner)
                .totalAmount(new BigDecimal("150.00"))
                .orderStatus(OrderStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("processPayment() - should pay order and send notification")
    void processPayment_ValidOrder_ReturnsPaidResponse() {
        PaymentRequest request = new PaymentRequest();
        request.setOrderId(10L);
        request.setPaymentMethod(PaymentMethod.UPI);

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(owner));
        given(orderRepository.findById(10L)).willReturn(Optional.of(order));
        given(paymentRepository.findByOrder(order)).willReturn(Optional.empty());
        given(paymentRepository.save(any(Payment.class))).willAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        PaymentResponse response = paymentService.processPayment(request);

        assertThat(response.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(response.getTransactionId()).startsWith("TXN-");
        assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
        then(notificationService).should().sendNotification(
                eq(owner), anyString(), eq(NotificationType.PAYMENT_SUCCESS)
        );
    }

    @Test
    @DisplayName("processPayment() - should reject cancelled order")
    void processPayment_CancelledOrder_ThrowsBadRequest() {
        order.setOrderStatus(OrderStatus.CANCELLED);
        PaymentRequest request = new PaymentRequest();
        request.setOrderId(10L);
        request.setPaymentMethod(PaymentMethod.CARD);

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(owner));
        given(orderRepository.findById(10L)).willReturn(Optional.of(order));

        assertThatThrownBy(() -> paymentService.processPayment(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cancelled order");
    }

    @Test
    @DisplayName("getPaymentByOrder() - should deny access to non-owner non-admin")
    void getPaymentByOrder_NonOwner_ThrowsAccessDenied() {
        order.setUser(otherUser);
        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(owner));
        given(orderRepository.findById(10L)).willReturn(Optional.of(order));

        assertThatThrownBy(() -> paymentService.getPaymentByOrder(10L))
                .isInstanceOf(AccessDeniedException.class);
    }
}
