package e_commerce.com.product.service;

import e_commerce.com.product.dto.ProductRequest;
import e_commerce.com.product.dto.ProductResponse;
import e_commerce.com.product.dto.ProductSearchRequest;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);

    List<ProductResponse> searchProducts(ProductSearchRequest searchRequest);
}