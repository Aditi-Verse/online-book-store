package com.bookstore.controller;

import com.bookstore.dto.response.WishlistResponse;
import com.bookstore.service.WishlistService;
import com.bookstore.util.ApiResponse;
import com.bookstore.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist Management", description = "Endpoints for wishlist modifications")
public class WishlistController {

    private final WishlistService wishlistService;
    private final AuthUtil authUtil;

    @GetMapping
    @Operation(summary = "View user wishlist", description = "Retrieves book wishlist items. Customer only.")
    public ResponseEntity<ApiResponse<WishlistResponse>> getWishlist(
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        WishlistResponse response = wishlistService.getWishlist(userId);
        return ResponseEntity.ok(ApiResponse.success("Wishlist retrieved", response));
    }

    @PostMapping("/items")
    @Operation(summary = "Add book to wishlist", description = "Inserts a book reference into the customer's wishlist. Customer only.")
    public ResponseEntity<ApiResponse<WishlistResponse>> addItem(
            @RequestParam Long bookId,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        WishlistResponse response = wishlistService.addItemToWishlist(userId, bookId);
        return ResponseEntity.ok(ApiResponse.success("Added to wishlist", response));
    }

    @DeleteMapping("/items/{bookId}")
    @Operation(summary = "Remove book from wishlist", description = "Removes a book reference. Customer only.")
    public ResponseEntity<ApiResponse<WishlistResponse>> removeItem(
            @PathVariable Long bookId,
            @RequestHeader(value = AuthUtil.USER_ID_HEADER, required = false) String headerUserId,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateCustomer(headerUserRole);
        Long userId = authUtil.getRequiredUserId(headerUserId);

        WishlistResponse response = wishlistService.removeItemFromWishlist(userId, bookId);
        return ResponseEntity.ok(ApiResponse.success("Removed from wishlist", response));
    }
}
