package e_commerce.com.order.controller;

import e_commerce.com.common.response.ApiResponse;
import e_commerce.com.order.dto.OrderRequest;
import e_commerce.com.order.dto.OrderResponse;
import e_commerce.com.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ─── User Endpoints ─────────────────────────────────────────────────────────

    /** Place an order from the authenticated user's cart */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Order placed successfully",
                        orderService.createOrder(request)
                ));
    }

    /** Get a single order by ID (user can only see their own; admin can see any) */
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order fetched successfully",
                        orderService.getOrderById(orderId)
                )
        );
    }

    /** Get all orders of the currently authenticated user (paginated) */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Orders fetched successfully",
                        orderService.getMyOrders(PageRequest.of(page, size))
                )
        );
    }

    /** Cancel an order (owner or admin, when PENDING or CONFIRMED) */
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order cancelled successfully",
                        orderService.cancelOrder(orderId)
                )
        );
    }

    // ─── Admin-Only Endpoints ────────────────────────────────────────────────────

    /** Get all orders across all users (paginated) — ADMIN ONLY */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "All orders fetched successfully",
                        orderService.getAllOrders(PageRequest.of(page, size))
                )
        );
    }

    /** Update an order's status — ADMIN ONLY */
    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Order status updated successfully",
                        orderService.updateOrderStatus(orderId, status)
                )
        );
    }
}
