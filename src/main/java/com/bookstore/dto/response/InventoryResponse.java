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
public class InventoryResponse {
    private Long id;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private int quantity;
    private int lowStockThreshold;
    private boolean isLowStock;
    private LocalDateTime updatedAt;
}
