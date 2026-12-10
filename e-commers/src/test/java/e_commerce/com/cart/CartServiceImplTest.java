package e_commerce.com.cart;

import e_commerce.com.cart.dto.CartRequest;
import e_commerce.com.cart.dto.CartResponse;
import e_commerce.com.cart.entity.Cart;
import e_commerce.com.cart.entity.CartItem;
import e_commerce.com.cart.repository.CartItemRepository;
import e_commerce.com.cart.repository.CartRepository;
import e_commerce.com.cart.service.CartServiceImpl;
import e_commerce.com.common.enums.Role;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.product.entity.Product;
import e_commerce.com.product.repository.ProductRepository;
import e_commerce.com.user.entity.User;
import e_commerce.com.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartService Unit Tests")
class CartServiceImplTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("john@example.com", null)
        );

        user = User.builder()
                .id(1L)
                .name("John")
                .email("john@example.com")
                .role(Role.ROLE_USER)
                .build();

        product = Product.builder()
                .id(10L)
                .name("Phone")
                .price(new BigDecimal("500.00"))
                .stock(5)
                .active(true)
                .build();

        cart = Cart.builder().id(1L).user(user).build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("addToCart() - should add item when stock is sufficient")
    void addToCart_SufficientStock_ReturnsCart() {
        CartRequest request = new CartRequest();
        request.setProductId(10L);
        request.setQuantity(2);

        CartItem savedItem = CartItem.builder()
                .id(1L)
                .cart(cart)
                .product(product)
                .quantity(2)
                .price(new BigDecimal("500.00"))
                .build();

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(user));
        given(productRepository.findById(10L)).willReturn(Optional.of(product));
        given(cartRepository.findByUser(user)).willReturn(Optional.of(cart));
        given(cartItemRepository.findByCartAndProduct(cart, product)).willReturn(Optional.empty());
        given(cartItemRepository.save(any(CartItem.class))).willReturn(savedItem);
        given(cartItemRepository.findByCart(cart)).willReturn(List.of(savedItem));

        CartResponse response = cartService.addToCart(request);

        assertThat(response.getTotalItems()).isEqualTo(2);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("1000.00");
    }

    @Test
    @DisplayName("addToCart() - should throw BadRequestException when quantity exceeds stock")
    void addToCart_InsufficientStock_ThrowsBadRequest() {
        CartRequest request = new CartRequest();
        request.setProductId(10L);
        request.setQuantity(10);

        given(userRepository.findByEmail("john@example.com")).willReturn(Optional.of(user));
        given(productRepository.findById(10L)).willReturn(Optional.of(product));
        given(cartRepository.findByUser(user)).willReturn(Optional.of(cart));
        given(cartItemRepository.findByCartAndProduct(cart, product)).willReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addToCart(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Insufficient stock");
    }
}
