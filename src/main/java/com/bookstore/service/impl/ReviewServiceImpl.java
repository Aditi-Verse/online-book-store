package com.bookstore.service.impl;

import com.bookstore.dto.request.ReviewRequest;
import com.bookstore.dto.response.ReviewResponse;
import com.bookstore.entity.Book;
import com.bookstore.entity.Review;
import com.bookstore.entity.User;
import com.bookstore.enums.Role;
import com.bookstore.exception.BusinessException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.exception.UnauthorizedException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.ReviewRepository;
import com.bookstore.repository.UserRepository;
import com.bookstore.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ReviewResponse submitReview(Long userId, ReviewRequest reviewRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Book book = bookRepository.findById(reviewRequest.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + reviewRequest.getBookId()));

        // Limit one review per book per customer
        reviewRepository.findByUserIdAndBookId(userId, book.getId()).ifPresent(r -> {
            throw new BusinessException("You have already reviewed this book. You can update your existing review instead.");
        });

        Review review = Review.builder()
                .user(user)
                .book(book)
                .rating(reviewRequest.getRating())
                .title(reviewRequest.getTitle())
                .comment(reviewRequest.getComment())
                .approved(true) // Auto approve for convenience
                .build();

        Review savedReview = reviewRepository.save(review);

        // Recalculate Book Average Rating Metrics
        updateBookRatingMetrics(book);

        return mapToResponse(savedReview);
    }

    @Override
    public List<ReviewResponse> getReviewsByBook(Long bookId) {
        return reviewRepository.findByBookIdAndApproved(bookId, true).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(Long userId, Long reviewId, ReviewRequest reviewRequest) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to edit this review.");
        }

        review.setRating(reviewRequest.getRating());
        review.setTitle(reviewRequest.getTitle());
        review.setComment(reviewRequest.getComment());

        Review updatedReview = reviewRepository.save(review);

        updateBookRatingMetrics(review.getBook());

        return mapToResponse(updatedReview);
    }

    @Override
    @Transactional
    public void deleteReview(Long userId, String userRole, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        // Admin or the owner can delete
        boolean isAdmin = Role.ADMIN.name().equalsIgnoreCase(userRole);
        boolean isOwner = review.getUser().getId().equals(userId);

        if (!isAdmin && !isOwner) {
            throw new UnauthorizedException("You do not have permission to delete this review.");
        }

        Book book = review.getBook();
        reviewRepository.delete(review);

        updateBookRatingMetrics(book);
    }

    private void updateBookRatingMetrics(Book book) {
        List<Review> reviews = reviewRepository.findByBookIdAndApproved(book.getId(), true);
        int totalReviews = reviews.size();
        double averageRating = 0.0;

        if (totalReviews > 0) {
            double sum = reviews.stream().mapToDouble(Review::getRating).sum();
            averageRating = Math.round((sum / totalReviews) * 10.0) / 10.0; // Round to 1 decimal place
        }

        book.setTotalReviews(totalReviews);
        book.setAverageRating(averageRating);
        bookRepository.save(book);
    }

    private ReviewResponse mapToResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .bookId(review.getBook().getId())
                .bookTitle(review.getBook().getTitle())
                .userId(review.getUser().getId())
                .username(review.getUser().getUsername())
                .rating(review.getRating())
                .title(review.getTitle())
                .comment(review.getComment())
                .approved(review.isApproved())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
