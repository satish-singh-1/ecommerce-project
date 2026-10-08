package e_commerce.com.cart.service;

import e_commerce.com.cart.dto.CartRequest;
import e_commerce.com.cart.dto.CartResponse;

public interface CartService {

    CartResponse addToCart(CartRequest request);

    CartResponse getCart();

    CartResponse updateQuantity(Long productId, Integer quantity);

    void removeItem(Long productId);

    void clearCart();
}