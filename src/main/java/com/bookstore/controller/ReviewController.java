package com.bookstore.controller;

import com.bookstore.dto.request.ReviewRequest;
import com.bookstore.dto.response.ReviewResponse;
import com.bookstore.service.ReviewService;
import com.bookstore.util.ApiResponse;
import com.bookstore.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews & Ratings", description = "Endpoints to submit and query book reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final AuthUtil authUtil;

    @PostMapping
    @Operation(summary = "Submit a book review", description = "Posts a rating (1-5) and feedback comment, recalculating book rating metrics. Customer only.")
    public ResponseEntity<ApiResponse<ReviewResponse>> submitReview(
            @Valid @RequestBody ReviewRequest reviewRequest,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        ReviewResponse response = reviewService.submitReview(userId, reviewRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review submitted successfully", response));
    }

    @GetMapping("/book/{bookId}")
    @Operation(summary = "Get reviews for a book", description = "Retrieves all approved reviews for a specific catalog book.")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getBookReviews(@PathVariable Long bookId) {
        List<ReviewResponse> response = reviewService.getReviewsByBook(bookId);
        return ResponseEntity.ok(ApiResponse.success("Book reviews retrieved", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update submitted review", description = "Edits rating and feedback comments. Owner customer only.")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest reviewRequest,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        ReviewResponse response = reviewService.updateReview(userId, id, reviewRequest);
        return ResponseEntity.ok(ApiResponse.success("Review updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete book review", description = "Removes review and updates rating aggregates. Owner customer or Admin only.")
    public ResponseEntity<ApiResponse<String>> deleteReview(
            @PathVariable Long id,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateLoggedIn(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        reviewService.deleteReview(userId, headerUserRole, id);
        return ResponseEntity.ok(ApiResponse.success("Review deleted successfully"));
    }
}
