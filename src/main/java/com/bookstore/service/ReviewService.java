package com.bookstore.service;

import com.bookstore.dto.request.ReviewRequest;
import com.bookstore.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {
    ReviewResponse submitReview(Long userId, ReviewRequest reviewRequest);
    List<ReviewResponse> getReviewsByBook(Long bookId);
    ReviewResponse updateReview(Long userId, Long reviewId, ReviewRequest reviewRequest);
    void deleteReview(Long userId, String userRole, Long reviewId);
}
