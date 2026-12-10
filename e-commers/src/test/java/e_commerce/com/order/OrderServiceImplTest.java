package e_commerce.com.order;

import e_commerce.com.cart.entity.Cart;
import e_commerce.com.cart.entity.CartItem;
import e_commerce.com.cart.repository.CartRepository;
import e_commerce.com.common.enums.NotificationType;
import e_commerce.com.common.enums.OrderStatus;
import e_commerce.com.common.enums.PaymentStatus;
import e_commerce.com.common.enums.Role;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.coupon.service.CouponService;
import e_commerce.com.notification.service.NotificationService;
import e_commerce.com.order.dto.OrderRequest;
import e_commerce.com.order.dto.OrderResponse;
import e_commerce.com.order.entity.Order;
import e_commerce.com.order.entity.OrderItem;
import e_commerce.com.order.repository.OrderRepository;
import e_commerce.com.order.service.OrderServiceImpl;
import e_commerce.com.product.entity.Product;
import e_commerce.com.product.repository.ProductRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProductRepository productRepository;
    @Mock private NotificationService notificationService;
    @Mock private CouponService couponService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User user;
    private User otherUser;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("john@example.com", null)
        );

        user = User.builder()
                .id(1L)
                .name("John")
                .email("john@example.com")
                .role(Role.ROLE_USER)
                .build();

        otherUser = User.builder()
                .id(2L)
                .name("Alice")
                .email("alice@example.com")
                .role(Role.ROLE_USER)
                .build();

        product = Product.builder()
                .id(10L)
                .name("Headphones")
                .price(new BigDecimal("100.00"))
                .stock(10)
                .active(true)
                .build();

        cart = Cart.builder()
                .id(1L)
                .user(user)
                .items(new ArrayList<>())
                .build();

        cart.getItems().add(
                CartItem.builder()
                        .id(1L)
                        .cart(cart)
                        .product(product)
                        .quantity(2)
                        .price(new BigDecimal("100.00"))
                        .build()
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("createOrder() - should decrement stock, apply coupon, clear cart, and notify user")
    void createOrder_WithCoupon_CreatesOrderAndNotifies() {
        OrderRequest request = OrderRequest.builder()
                .shippingAddress("123 Main St")
                .couponCode("SAVE20")
                .build();

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(user));
        given(cartRepository.findByUser(user)).willReturn(Optional.of(cart));
        given(couponService.applyCoupon("SAVE20", new BigDecimal("200.00")))
                .willReturn(new BigDecimal("20.00"));
        given(orderRepository.save(any(Order.class))).willAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(99L);
            return o;
        });

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.getId()).isEqualTo(99L);
        assertThat(response.getDiscountAmount()).isEqualByComparingTo("20.00");
        assertThat(response.getTotalAmount()).isEqualByComparingTo("180.00");
        assertThat(product.getStock()).isEqualTo(8);
        assertThat(cart.getItems()).isEmpty();
        then(notificationService).should().sendNotification(
                eq(user), anyString(), eq(NotificationType.ORDER_PLACED)
        );
    }

    @Test
    @DisplayName("getOrderById() - should deny access when another non-admin user requests order")
    void getOrderById_DifferentUser_ThrowsAccessDenied() {
        Order order = Order.builder()
                .id(5L)
                .orderNumber("ORD-123")
                .user(otherUser)
                .totalAmount(new BigDecimal("50.00"))
                .orderStatus(OrderStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(user));
        given(orderRepository.findById(5L)).willReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.getOrderById(5L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("cancelOrder() - should restore stock and mark paid order refunded")
    void cancelOrder_PendingPaidOrder_RestoresStockAndRefunds() {
        Order order = Order.builder()
                .id(5L)
                .orderNumber("ORD-123")
                .user(user)
                .totalAmount(new BigDecimal("200.00"))
                .orderStatus(OrderStatus.PENDING)
                .paymentStatus(PaymentStatus.PAID)
                .orderItems(new ArrayList<>(List.of(
                        OrderItem.builder()
                                .product(product)
                                .quantity(2)
                                .price(new BigDecimal("100.00"))
                                .subtotal(new BigDecimal("200.00"))
                                .build()
                )))
                .build();

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(user));
        given(orderRepository.findById(5L)).willReturn(Optional.of(order));
        given(orderRepository.save(any(Order.class))).willAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.cancelOrder(5L);

        assertThat(response.getOrderStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(response.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(product.getStock()).isEqualTo(12);
        then(notificationService).should().sendNotification(
                eq(user), anyString(), eq(NotificationType.ORDER_CANCELLED)
        );
    }

    @Test
    @DisplayName("updateOrderStatus() - should throw BadRequestException for invalid status string")
    void updateOrderStatus_InvalidStatus_ThrowsBadRequest() {
        Order order = Order.builder()
                .id(5L)
                .orderStatus(OrderStatus.PENDING)
                .build();

        given(orderRepository.findById(5L)).willReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus(5L, "UNKNOWN_STATUS"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid order status");
    }
}
