package e_commerce.com.product;

import e_commerce.com.category.entity.Category;
import e_commerce.com.category.repository.CategoryRepository;
import e_commerce.com.common.exception.ResourceNotFoundException;
import e_commerce.com.product.dto.ProductRequest;
import e_commerce.com.product.dto.ProductResponse;
import e_commerce.com.product.entity.Product;
import e_commerce.com.product.repository.ProductRepository;
import e_commerce.com.product.service.ProductServiceImpl;
import e_commerce.com.product.specification.ProductSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceImplTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Category mockCategory;
    private Product mockProduct;

    @BeforeEach
    void setUp() {
        mockCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .build();

        mockProduct = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("High-end laptop")
                .price(new BigDecimal("999.99"))
                .stock(10)
                .active(true)
                .category(mockCategory)
                .build();
    }

    // ─── Create Product ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("createProduct() - should create and return product")
    void createProduct_ValidRequest_ReturnsProductResponse() {
        // Given
        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setDescription("High-end laptop");
        request.setPrice(new BigDecimal("999.99"));
        request.setStock(10);
        request.setCategoryId(1L);

        given(categoryRepository.findById(1L)).willReturn(Optional.of(mockCategory));
        given(productRepository.save(any(Product.class))).willReturn(mockProduct);

        // When
        ProductResponse response = productService.createProduct(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Laptop");
        assertThat(response.getPrice()).isEqualByComparingTo(new BigDecimal("999.99"));
        assertThat(response.getCategoryName()).isEqualTo("Electronics");
    }

    @Test
    @DisplayName("createProduct() - should throw when category not found")
    void createProduct_InvalidCategory_ThrowsResourceNotFoundException() {
        // Given
        ProductRequest request = new ProductRequest();
        request.setName("Laptop");
        request.setPrice(new BigDecimal("999.99"));
        request.setStock(5);
        request.setCategoryId(99L);

        given(categoryRepository.findById(99L)).willReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Category not found");
    }

    // ─── Get All Products ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllProducts() - should return paginated products")
    void getAllProducts_ReturnsPage() {
        // Given
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(mockProduct), pageable, 1);

        given(productRepository.findAll(pageable)).willReturn(productPage);

        // When
        Page<ProductResponse> result = productService.getAllProducts(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Laptop");
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    // ─── Get By ID ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getProductById() - should return product when found")
    void getProductById_ExistingId_ReturnsProduct() {
        // Given
        given(productRepository.findById(1L)).willReturn(Optional.of(mockProduct));

        // When
        ProductResponse response = productService.getProductById(1L);

        // Then
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Laptop");
    }

    @Test
    @DisplayName("getProductById() - should throw when product not found")
    void getProductById_NonExistingId_ThrowsResourceNotFoundException() {
        // Given
        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> productService.getProductById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found");
    }

    // ─── Delete Product ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteProduct() - should delete product successfully")
    void deleteProduct_ExistingId_DeletesProduct() {
        // Given
        given(productRepository.findById(1L)).willReturn(Optional.of(mockProduct));
        willDoNothing().given(productRepository).delete(mockProduct);

        // When
        productService.deleteProduct(1L);

        // Then
        then(productRepository).should().delete(mockProduct);
    }
}
