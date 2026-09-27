package e_commerce.com.pement.service;

import e_commerce.com.pement.dto.PaymentRequest;
import e_commerce.com.pement.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse processPayment(PaymentRequest request);

    PaymentResponse getPaymentByOrder(Long orderId);

    List<PaymentResponse> getAllPayments();
}
