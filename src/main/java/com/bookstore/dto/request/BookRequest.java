package com.bookstore.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRequest {

    @NotBlank(message = "Book title is required")
    @Size(max = 255, message = "Book title cannot exceed 255 characters")
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 150, message = "Author name cannot exceed 150 characters")
    private String author;

    @NotBlank(message = "ISBN is required")
    @Size(max = 20, message = "ISBN cannot exceed 20 characters")
    private String isbn;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @DecimalMin(value = "0.0", message = "Discount price cannot be negative")
    private BigDecimal discountPrice;

    private String publisher;

    private LocalDate publishedDate;

    @Size(max = 10, message = "Language code cannot exceed 10 characters")
    private String language;

    @Min(value = 1, message = "Pages must be at least 1")
    private Integer pages;

    @Size(max = 500, message = "Cover image URL cannot exceed 500 characters")
    private String coverImageUrl;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @Min(value = 0, message = "Initial quantity cannot be negative")
    @Builder.Default
    private int initialStock = 0;
}
