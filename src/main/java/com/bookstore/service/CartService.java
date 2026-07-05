package com.bookstore.service;

import com.bookstore.dto.request.CartItemRequest;
import com.bookstore.dto.response.CartResponse;

public interface CartService {
    CartResponse getCart(Long userId);
    CartResponse addItemToCart(Long userId, CartItemRequest cartItemRequest);
    CartResponse updateCartItemQuantity(Long userId, Long cartItemId, int quantity);
    CartResponse removeItemFromCart(Long userId, Long cartItemId);
    void clearCart(Long userId);
}
