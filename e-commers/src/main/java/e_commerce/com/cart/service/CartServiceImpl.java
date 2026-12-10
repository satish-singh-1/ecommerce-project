package e_commerce.com.cart.service;

import e_commerce.com.cart.dto.CartItemResponse;
import e_commerce.com.cart.dto.CartRequest;
import e_commerce.com.cart.dto.CartResponse;
import e_commerce.com.cart.entity.Cart;
import e_commerce.com.cart.entity.CartItem;
import e_commerce.com.cart.repository.CartItemRepository;
import e_commerce.com.cart.repository.CartRepository;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.common.exception.ResourceNotFoundException;
import e_commerce.com.product.entity.Product;
import e_commerce.com.product.repository.ProductRepository;
import e_commerce.com.user.entity.User;
import e_commerce.com.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public CartResponse addToCart(CartRequest request) {

        User user = getCurrentUser();

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (Boolean.FALSE.equals(product.getActive())) {
            throw new BadRequestException("Product is currently unavailable");
        }

        Cart cart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .user(user)
                            .build();
                    return cartRepository.save(newCart);
                });

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElse(null);

        int newQuantity = (cartItem == null)
                ? request.getQuantity()
                : cartItem.getQuantity() + request.getQuantity();

        if (product.getStock() < newQuantity) {
            throw new BadRequestException(
                    "Insufficient stock for product: " + product.getName()
                            + " (available: " + product.getStock() + ")"
            );
        }

        if (cartItem == null) {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(newQuantity)
                    .price(product.getPrice())
                    .build();
            cart.getItems().add(cartItem);
        } else {
            cartItem.setQuantity(newQuantity);
            cartItem.setPrice(product.getPrice());
        }

        cartItemRepository.save(cartItem);

        return buildCartResponse(user, cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart() {

        User user = getCurrentUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        return buildCartResponse(user, cart);
    }

    @Override
    public CartResponse updateQuantity(Long productId, Integer quantity) {

        User user = getCurrentUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart item not found"));

        if (quantity <= 0) {
            cart.getItems().remove(cartItem);
            cartItemRepository.delete(cartItem);
        } else {
            if (Boolean.FALSE.equals(product.getActive())) {
                throw new BadRequestException("Product is currently unavailable");
            }
            if (product.getStock() < quantity) {
                throw new BadRequestException(
                        "Insufficient stock for product: " + product.getName()
                                + " (available: " + product.getStock() + ")"
                );
            }
            cartItem.setQuantity(quantity);
            cartItem.setPrice(product.getPrice());
            cartItemRepository.save(cartItem);
        }

        return buildCartResponse(user, cart);
    }

    @Override
    public void removeItem(Long productId) {

        User user = getCurrentUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart item not found"));

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);
    }

    @Override
    public void clearCart() {

        User user = getCurrentUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        cart.getItems().clear();
        cartItemRepository.deleteByCart(cart);
    }

    private CartResponse buildCartResponse(User user, Cart cart) {

        List<CartItem> items = cartItemRepository.findByCart(cart);
        List<CartItemResponse> responses = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem item : items) {
            BigDecimal itemTotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(itemTotal);
            totalItems += item.getQuantity();

            responses.add(
                    CartItemResponse.builder()
                            .productId(item.getProduct().getId())
                            .productName(item.getProduct().getName())
                            .imageUrl(item.getProduct().getImageUrl())
                            .price(item.getPrice())
                            .quantity(item.getQuantity())
                            .totalPrice(itemTotal)
                            .build()
            );
        }

        return CartResponse.builder()
                .cartId(cart.getId())
                .userId(user.getId())
                .items(responses)
                .totalAmount(total)
                .totalItems(totalItems)
                .build();
    }
}
