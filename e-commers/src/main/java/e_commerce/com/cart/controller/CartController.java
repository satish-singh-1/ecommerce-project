package e_commerce.com.cart.controller;

import e_commerce.com.cart.dto.CartRequest;
import e_commerce.com.cart.dto.CartResponse;
import e_commerce.com.cart.service.CartService;
import e_commerce.com.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /** Add a product to the authenticated user's cart */
    @PostMapping
    public ResponseEntity<ApiResponse<CartResponse>> addToCart(
            @Valid @RequestBody CartRequest request
    ) {
        CartResponse response = cartService.addToCart(request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Product added to cart",
                        response
                )
        );
    }

    /** Get the authenticated user's cart */
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart() {

        CartResponse response = cartService.getCart();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart fetched successfully",
                        response
                )
        );
    }

    /** Update quantity of a product in the authenticated user's cart */
    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateQuantity(
            @PathVariable Long productId,
            @RequestParam Integer quantity
    ) {
        CartResponse response = cartService.updateQuantity(productId, quantity);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart updated successfully",
                        response
                )
        );
    }

    /** Remove a specific product from the authenticated user's cart */
    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeItem(
            @PathVariable Long productId
    ) {
        cartService.removeItem(productId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Item removed successfully",
                        null
                )
        );
    }

    /** Clear all items from the authenticated user's cart */
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart() {

        cartService.clearCart();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart cleared successfully",
                        null
                )
        );
    }
}
