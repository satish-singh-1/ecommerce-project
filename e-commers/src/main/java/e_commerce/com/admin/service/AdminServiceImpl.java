package e_commerce.com.admin.service;

import e_commerce.com.admin.dto.DashboardResponse;
import e_commerce.com.category.repository.CategoryRepository;
import e_commerce.com.common.enums.OrderStatus;
import e_commerce.com.common.enums.PaymentStatus;
import e_commerce.com.order.repository.OrderRepository;
import e_commerce.com.product.repository.ProductRepository;
import e_commerce.com.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public DashboardResponse getDashboardStats() {

        long totalUsers = userRepository.count();
        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();
        long totalCategories = categoryRepository.count();

        BigDecimal totalRevenue = orderRepository.findAll()
                .stream()
                .filter(o -> PaymentStatus.PAID.equals(o.getPaymentStatus()))
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long pendingOrders = orderRepository.findAll()
                .stream()
                .filter(o -> OrderStatus.PENDING.equals(o.getOrderStatus()))
                .count();

        long deliveredOrders = orderRepository.findAll()
                .stream()
                .filter(o -> OrderStatus.DELIVERED.equals(o.getOrderStatus()))
                .count();

        return DashboardResponse.builder()
                .totalUsers(totalUsers)
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalCategories(totalCategories)
                .totalRevenue(totalRevenue)
                .pendingOrders(pendingOrders)
                .deliveredOrders(deliveredOrders)
                .build();
    }
}
