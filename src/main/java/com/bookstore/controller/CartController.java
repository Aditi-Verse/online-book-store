package com.bookstore.controller;

import com.bookstore.dto.request.CartItemRequest;
import com.bookstore.dto.response.CartResponse;
import com.bookstore.service.CartService;
import com.bookstore.util.ApiResponse;
import com.bookstore.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Tag(name = "Shopping Cart", description = "Endpoints for managing items inside customer's cart")
public class CartController {

    private final CartService cartService;
    private final AuthUtil authUtil;

    @GetMapping
    @Operation(summary = "View user shopping cart", description = "Returns active cart details. Customer only.")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        CartResponse response = cartService.getCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Cart retrieved successfully", response));
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to cart", description = "Adds a book with quantity to the shopping cart, validating stock availability. Customer only.")
    public ResponseEntity<ApiResponse<CartResponse>> addItemToCart(
            @Valid @RequestBody CartItemRequest cartItemRequest,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        CartResponse response = cartService.addItemToCart(userId, cartItemRequest);
        return ResponseEntity.ok(ApiResponse.success("Item added to cart", response));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity", description = "Adjusts item count within the cart, validating stock. Customer only.")
    public ResponseEntity<ApiResponse<CartResponse>> updateCartItem(
            @PathVariable Long itemId,
            @RequestParam int quantity,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        CartResponse response = cartService.updateCartItemQuantity(userId, itemId, quantity);
        return ResponseEntity.ok(ApiResponse.success("Cart item quantity updated", response));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove item from cart", description = "Deletes selected line item from cart. Customer only.")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @PathVariable Long itemId,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        CartResponse response = cartService.removeItemFromCart(userId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item removed from cart", response));
    }

    @DeleteMapping
    @Operation(summary = "Clear shopping cart", description = "Purges all entries from customer cart. Customer only.")
    public ResponseEntity<ApiResponse<String>> clearCart(
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResponse.success("Cart cleared successfully"));
    }
}
