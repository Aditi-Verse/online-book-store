package com.bookstore.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {
    private Long id;
    private Long bookId;
    private String bookTitle;
    private Long userId;
    private String username;
    private int rating;
    private String title;
    private String comment;
    private boolean approved;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
