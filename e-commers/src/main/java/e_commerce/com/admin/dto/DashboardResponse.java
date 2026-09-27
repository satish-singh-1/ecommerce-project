package e_commerce.com.admin.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DashboardResponse {
    private Long totalUsers;
    private Long totalProducts;
    private Long totalOrders;
    private Long totalCategories;
    private BigDecimal totalRevenue;
    private Long pendingOrders;
    private Long deliveredOrders;
}
