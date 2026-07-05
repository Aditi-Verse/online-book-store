package com.bookstore.service;

import com.bookstore.dto.response.WishlistResponse;

public interface WishlistService {
    WishlistResponse getWishlist(Long userId);
    WishlistResponse addItemToWishlist(Long userId, Long bookId);
    WishlistResponse removeItemFromWishlist(Long userId, Long bookId);
}
