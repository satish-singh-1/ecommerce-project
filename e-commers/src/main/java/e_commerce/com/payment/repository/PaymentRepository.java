package e_commerce.com.payment.repository;

import e_commerce.com.order.entity.Order;
import e_commerce.com.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrder(Order order);
}
