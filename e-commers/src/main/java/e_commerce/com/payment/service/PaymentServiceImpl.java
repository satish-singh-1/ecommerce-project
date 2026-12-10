package e_commerce.com.payment.service;

import e_commerce.com.common.enums.NotificationType;
import e_commerce.com.common.enums.OrderStatus;
import e_commerce.com.common.enums.PaymentStatus;
import e_commerce.com.common.enums.Role;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.common.exception.ResourceNotFoundException;
import e_commerce.com.notification.service.NotificationService;
import e_commerce.com.order.entity.Order;
import e_commerce.com.order.repository.OrderRepository;
import e_commerce.com.payment.dto.PaymentRequest;
import e_commerce.com.payment.dto.PaymentResponse;
import e_commerce.com.payment.entity.Payment;
import e_commerce.com.payment.repository.PaymentRepository;
import e_commerce.com.user.entity.User;
import e_commerce.com.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {

        User currentUser = getCurrentUser();

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getUser().getId().equals(currentUser.getId())
                && currentUser.getRole() != Role.ROLE_ADMIN) {
            throw new AccessDeniedException("You are not authorized to pay for this order");
        }

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot process payment for a cancelled order");
        }

        paymentRepository.findByOrder(order).ifPresent(p -> {
            throw new BadRequestException("Payment already exists for this order");
        });

        String txnId = (request.getTransactionId() != null && !request.getTransactionId().isBlank())
                ? request.getTransactionId()
                : "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PAID)
                .transactionId(txnId)
                .build();

        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);

        Payment savedPayment = paymentRepository.save(payment);

        notificationService.sendNotification(
                order.getUser(),
                "Payment of " + order.getTotalAmount() + " received for order " + order.getOrderNumber(),
                NotificationType.PAYMENT_SUCCESS
        );

        return mapToResponse(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrder(Long orderId) {

        User currentUser = getCurrentUser();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getUser().getId().equals(currentUser.getId())
                && currentUser.getRole() != Role.ROLE_ADMIN) {
            throw new AccessDeniedException("You are not authorized to view this payment");
        }

        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for this order"));

        return mapToResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrder().getId())
                .orderNumber(payment.getOrder().getOrderNumber())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(payment.getPaymentStatus())
                .transactionId(payment.getTransactionId())
                .paymentDate(payment.getPaymentDate())
                .build();
    }
}
