package com.bookstore.repository;

import com.bookstore.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    Optional<WishlistItem> findByWishlistIdAndBookId(Long wishlistId, Long bookId);

    void deleteByWishlistIdAndBookId(Long wishlistId, Long bookId);
}
