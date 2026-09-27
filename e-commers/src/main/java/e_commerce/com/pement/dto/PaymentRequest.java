package e_commerce.com.pement.dto;

import e_commerce.com.common.enums.PaymentMethod;
import lombok.Data;

@Data
public class PaymentRequest {
    private Long orderId;
    private PaymentMethod paymentMethod;
    private String transactionId;
}
