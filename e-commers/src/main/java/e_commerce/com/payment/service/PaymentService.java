package e_commerce.com.payment.service;

import e_commerce.com.payment.dto.PaymentRequest;
import e_commerce.com.payment.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse processPayment(PaymentRequest request);

    PaymentResponse getPaymentByOrder(Long orderId);

    List<PaymentResponse> getAllPayments();
}
