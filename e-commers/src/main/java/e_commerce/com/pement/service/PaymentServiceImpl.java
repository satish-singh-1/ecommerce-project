package e_commerce.com.pement.service;

import e_commerce.com.common.enums.PaymentStatus;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.common.exception.ResourceNotFoundException;
import e_commerce.com.order.entity.Order;
import e_commerce.com.order.repository.OrderRepository;
import e_commerce.com.pement.dto.PaymentRequest;
import e_commerce.com.pement.dto.PaymentResponse;
import e_commerce.com.pement.entity.Payment;
import e_commerce.com.pement.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        paymentRepository.findByOrder(order).ifPresent(p -> {
            throw new BadRequestException("Payment already exists for this order");
        });

        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PAID)
                .transactionId(request.getTransactionId())
                .build();

        // Update order payment status
        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);

        return mapToResponse(paymentRepository.save(payment));
    }

    @Override
    public PaymentResponse getPaymentByOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for this order"));

        return mapToResponse(payment);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {

        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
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
