package e_commerce.com.wishlist.controller;

import e_commerce.com.common.response.ApiResponse;
import e_commerce.com.wishlist.dto.WishlistRequest;
import e_commerce.com.wishlist.dto.WishlistResponse;
import e_commerce.com.wishlist.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping
    public ResponseEntity<ApiResponse<WishlistResponse>> addToWishlist(
            @Valid @RequestBody WishlistRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Product added to wishlist",
                        wishlistService.addToWishlist(request)
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WishlistResponse>>> getWishlist() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Wishlist fetched successfully",
                        wishlistService.getWishlist()
                )
        );
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(
            @PathVariable Long productId
    ) {
        wishlistService.removeFromWishlist(productId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Product removed from wishlist successfully",
                        null
                )
        );
    }
}
