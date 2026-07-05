package com.bookstore.controller;

import com.bookstore.dto.response.InventoryResponse;
import com.bookstore.service.InventoryService;
import com.bookstore.util.ApiResponse;
import com.bookstore.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory Management", description = "Endpoints for Admin stock auditing and thresholds updates")
public class InventoryController {

    private final InventoryService inventoryService;
    private final AuthUtil authUtil;

    @GetMapping
    @Operation(summary = "List all inventory records", description = "Audits stock levels of all catalog items. Admin only.")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventory(
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        List<InventoryResponse> response = inventoryService.getAllInventory();
        return ResponseEntity.ok(ApiResponse.success("All inventory records fetched", response));
    }

    @GetMapping("/{bookId}")
    @Operation(summary = "Get inventory of specific book", description = "Retrieves stock and alert levels for a given book. Admin only.")
    public ResponseEntity<ApiResponse<InventoryResponse>> getStock(
            @PathVariable Long bookId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        InventoryResponse response = inventoryService.getStockByBookId(bookId);
        return ResponseEntity.ok(ApiResponse.success("Stock details retrieved", response));
    }

    @PutMapping("/{bookId}")
    @Operation(summary = "Update book stock and threshold values", description = "Allows manual replenishment of inventory and threshold alerts. Admin only.")
    public ResponseEntity<ApiResponse<InventoryResponse>> updateStock(
            @PathVariable Long bookId,
            @RequestParam int quantity,
            @RequestParam(defaultValue = "5") int lowStockThreshold,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        InventoryResponse response = inventoryService.updateStock(bookId, quantity, lowStockThreshold);
        return ResponseEntity.ok(ApiResponse.success("Stock details updated successfully", response));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock warnings", description = "Lists books currently operating below their configured threshold limit. Admin only.")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getLowStock(
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        List<InventoryResponse> response = inventoryService.getLowStockAlerts();
        return ResponseEntity.ok(ApiResponse.success("Low stock warnings retrieved", response));
    }
}
