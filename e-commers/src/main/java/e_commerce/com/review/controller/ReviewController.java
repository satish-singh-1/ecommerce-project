package e_commerce.com.review.controller;

import e_commerce.com.common.response.ApiResponse;
import e_commerce.com.review.dto.ReviewRequest;
import e_commerce.com.review.dto.ReviewResponse;
import e_commerce.com.review.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> addReview(
            @Valid @RequestBody ReviewRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        new ApiResponse<>(
                                true,
                                "Review added successfully",
                                reviewService.addReview(request)
                        )
                );
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getReviewsByProduct(
            @PathVariable Long productId
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Reviews fetched successfully",
                        reviewService.getReviewsByProduct(productId)
                )
        );
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getMyReviews() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "My reviews fetched successfully",
                        reviewService.getMyReviews()
                )
        );
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewRequest request
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Review updated successfully",
                        reviewService.updateReview(reviewId, request)
                )
        );
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(
            @PathVariable Long reviewId
    ) {
        reviewService.deleteReview(reviewId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Review deleted successfully",
                        null
                )
        );
    }
}
