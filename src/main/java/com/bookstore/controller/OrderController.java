package com.bookstore.controller;

import com.bookstore.dto.request.OrderRequest;
import com.bookstore.dto.response.OrderResponse;
import com.bookstore.enums.OrderStatus;
import com.bookstore.service.OrderService;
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
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders Management", description = "Endpoints to place, view, update and cancel orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthUtil authUtil;

    @PostMapping
    @Operation(summary = "Place a new order", description = "Checkout items currently present in the customer's cart, deducts stock, and clears the cart. Customer only.")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @Valid @RequestBody OrderRequest orderRequest,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        OrderResponse response = orderService.placeOrder(userId, orderRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details", description = "Fetches a specific order record. Owner customer or Admin only.")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long id,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        OrderResponse response = orderService.getOrderById(id);
        authUtil.validateOwnerOrAdmin(response.getUserId(), headerUserId, headerUserRole);

        return ResponseEntity.ok(ApiResponse.success("Order details retrieved", response));
    }

    @GetMapping("/my")
    @Operation(summary = "Get current customer order history", description = "Retrieves all orders placed by the customer. Customer only.")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrderHistory(
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        List<OrderResponse> response = orderService.getOrderHistory(userId);
        return ResponseEntity.ok(ApiResponse.success("Order history retrieved", response));
    }

    @GetMapping
    @Operation(summary = "List all orders", description = "Lists all customer orders in the system. Admin only.")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders(
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        List<OrderResponse> response = orderService.getAllOrders();
        return ResponseEntity.ok(ApiResponse.success("All orders retrieved successfully", response));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status", description = "Updates status and triggers stock rollback if cancelled. Admin only.")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        OrderResponse response = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Order status updated successfully", response));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel order", description = "Cancels a pending or confirmed order and returns stock. Customer owner only.")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        OrderResponse response = orderService.cancelOrder(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled successfully", response));
    }
}
