package e_commerce.com.pement.controller;

import e_commerce.com.common.response.ApiResponse;
import e_commerce.com.pement.dto.PaymentRequest;
import e_commerce.com.pement.dto.PaymentResponse;
import e_commerce.com.pement.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @RequestBody PaymentRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                true,
                                "Payment processed successfully",
                                paymentService.processPayment(request)
                        )
                );
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrder(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Payment fetched successfully",
                        paymentService.getPaymentByOrder(orderId)
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Payments fetched successfully",
                        paymentService.getAllPayments()
                )
        );
    }
}
