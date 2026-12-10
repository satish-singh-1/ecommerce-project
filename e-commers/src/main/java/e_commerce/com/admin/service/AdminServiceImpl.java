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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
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

        BigDecimal totalRevenue = orderRepository.sumTotalAmountByPaymentStatus(PaymentStatus.PAID);
        long pendingOrders = orderRepository.countByOrderStatus(OrderStatus.PENDING);
        long deliveredOrders = orderRepository.countByOrderStatus(OrderStatus.DELIVERED);

        return DashboardResponse.builder()
                .totalUsers(totalUsers)
                .totalProducts(totalProducts)
                .totalOrders(totalOrders)
                .totalCategories(totalCategories)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .pendingOrders(pendingOrders)
                .deliveredOrders(deliveredOrders)
                .build();
    }
}
