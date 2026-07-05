package com.bookstore.service;

import com.bookstore.dto.response.InventoryResponse;

import java.util.List;

public interface InventoryService {
    List<InventoryResponse> getAllInventory();
    InventoryResponse getStockByBookId(Long bookId);
    InventoryResponse updateStock(Long bookId, int quantity, int lowStockThreshold);
    List<InventoryResponse> getLowStockAlerts();
}
