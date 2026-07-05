package com.bookstore.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String description;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private String publisher;
    private LocalDate publishedDate;
    private String language;
    private Integer pages;
    private String coverImageUrl;
    private Long categoryId;
    private String categoryName;
    private int stockQuantity;
    private double averageRating;
    private int totalReviews;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
