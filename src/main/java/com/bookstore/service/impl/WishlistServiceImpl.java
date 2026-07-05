package com.bookstore.service.impl;

import com.bookstore.dto.response.WishlistItemResponse;
import com.bookstore.dto.response.WishlistResponse;
import com.bookstore.entity.Book;
import com.bookstore.entity.Wishlist;
import com.bookstore.entity.WishlistItem;
import com.bookstore.exception.BusinessException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.WishlistItemRepository;
import com.bookstore.repository.WishlistRepository;
import com.bookstore.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final BookRepository bookRepository;

    @Override
    public WishlistResponse getWishlist(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found for user: " + userId));
        return mapToResponse(wishlist);
    }

    @Override
    @Transactional
    public WishlistResponse addItemToWishlist(Long userId, Long bookId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found for user: " + userId));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        boolean exists = wishlist.getItems().stream()
                .anyMatch(item -> item.getBook().getId().equals(bookId));

        if (exists) {
            throw new BusinessException("Book is already present in your wishlist.");
        }

        WishlistItem item = WishlistItem.builder()
                .wishlist(wishlist)
                .book(book)
                .build();

        wishlistItemRepository.save(item);
        wishlist.getItems().add(item);

        return mapToResponse(wishlist);
    }

    @Override
    @Transactional
    public WishlistResponse removeItemFromWishlist(Long userId, Long bookId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found for user: " + userId));

        WishlistItem targetItem = wishlist.getItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Book not found in wishlist."));

        wishlist.getItems().remove(targetItem);
        wishlistItemRepository.delete(targetItem);

        return mapToResponse(wishlist);
    }

    private WishlistResponse mapToResponse(Wishlist wishlist) {
        List<WishlistItemResponse> items = wishlist.getItems().stream()
                .map(item -> WishlistItemResponse.builder()
                        .id(item.getId())
                        .bookId(item.getBook().getId())
                        .bookTitle(item.getBook().getTitle())
                        .bookAuthor(item.getBook().getAuthor())
                        .coverImageUrl(item.getBook().getCoverImageUrl())
                        .averageRating(item.getBook().getAverageRating())
                        .addedAt(item.getAddedAt())
                        .build())
                .collect(Collectors.toList());

        return WishlistResponse.builder()
                .id(wishlist.getId())
                .userId(wishlist.getUser().getId())
                .items(items)
                .build();
    }
}
