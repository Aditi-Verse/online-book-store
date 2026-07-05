package com.bookstore.service.impl;

import com.bookstore.dto.response.InventoryResponse;
import com.bookstore.entity.Book;
import com.bookstore.entity.Inventory;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.InventoryRepository;
import com.bookstore.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final BookRepository bookRepository;

    @Override
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public InventoryResponse getStockByBookId(Long bookId) {
        Inventory inventory = inventoryRepository.findByBookId(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory details not found for book: " + bookId));
        return mapToResponse(inventory);
    }

    @Override
    @Transactional
    public InventoryResponse updateStock(Long bookId, int quantity, int lowStockThreshold) {
        Inventory inventory = inventoryRepository.findByBookId(bookId)
                .orElseGet(() -> {
                    Book book = bookRepository.findById(bookId)
                            .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
                    return Inventory.builder().book(book).build();
                });

        inventory.setQuantity(quantity);
        inventory.setLowStockThreshold(lowStockThreshold);
        
        Inventory savedInventory = inventoryRepository.save(inventory);
        return mapToResponse(savedInventory);
    }

    @Override
    public List<InventoryResponse> getLowStockAlerts() {
        return inventoryRepository.findLowStockBooks().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return InventoryResponse.builder()
                .id(inventory.getId())
                .bookId(inventory.getBook().getId())
                .bookTitle(inventory.getBook().getTitle())
                .bookIsbn(inventory.getBook().getIsbn())
                .quantity(inventory.getQuantity())
                .lowStockThreshold(inventory.getLowStockThreshold())
                .isLowStock(inventory.getQuantity() <= inventory.getLowStockThreshold())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}
