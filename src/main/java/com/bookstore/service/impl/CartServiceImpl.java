package com.bookstore.service.impl;

import com.bookstore.dto.request.CartItemRequest;
import com.bookstore.dto.response.CartItemResponse;
import com.bookstore.dto.response.CartResponse;
import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.Inventory;
import com.bookstore.exception.BusinessException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.InventoryRepository;
import com.bookstore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    public CartResponse getCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItemToCart(Long userId, CartItemRequest cartItemRequest) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));

        Book book = bookRepository.findById(cartItemRequest.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + cartItemRequest.getBookId()));

        Inventory inventory = inventoryRepository.findByBookId(book.getId())
                .orElseThrow(() -> new BusinessException("Inventory entry missing for book: " + book.getTitle()));

        if (inventory.getQuantity() < cartItemRequest.getQuantity()) {
            throw new BusinessException("Requested quantity exceeds available stock (" + inventory.getQuantity() + " left)");
        }

        CartItem cartItem = cartItemRepository.findByCartIdAndBookId(cart.getId(), book.getId())
                .orElse(null);

        if (cartItem != null) {
            int newQuantity = cartItem.getQuantity() + cartItemRequest.getQuantity();
            if (inventory.getQuantity() < newQuantity) {
                throw new BusinessException("Cannot add requested amount. Total quantity in cart would exceed available stock.");
            }
            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .book(book)
                    .quantity(cartItemRequest.getQuantity())
                    .unitPrice(book.getDiscountPrice() != null ? book.getDiscountPrice() : book.getPrice())
                    .build();
            cartItemRepository.save(cartItem);
            cart.getItems().add(cartItem);
        }

        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse updateCartItemQuantity(Long userId, Long cartItemId, int quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));

        if (!cartItem.getCart().getUser().getId().equals(userId)) {
            throw new BusinessException("Unauthorized edit of another user's cart item");
        }

        Inventory inventory = inventoryRepository.findByBookId(cartItem.getBook().getId())
                .orElseThrow(() -> new BusinessException("Inventory not found for book"));

        if (inventory.getQuantity() < quantity) {
            throw new BusinessException("Cannot update quantity. Only " + inventory.getQuantity() + " items are in stock.");
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        return mapToResponse(cartItem.getCart());
    }

    @Override
    @Transactional
    public CartResponse removeItemFromCart(Long userId, Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));

        Cart cart = cartItem.getCart();
        if (!cart.getUser().getId().equals(userId)) {
            throw new BusinessException("Unauthorized edit of another user's cart item");
        }

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);

        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));

        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private CartResponse mapToResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(item -> CartItemResponse.builder()
                        .id(item.getId())
                        .bookId(item.getBook().getId())
                        .bookTitle(item.getBook().getTitle())
                        .bookAuthor(item.getBook().getAuthor())
                        .coverImageUrl(item.getBook().getCoverImageUrl())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(items)
                .totalAmount(cart.getTotalAmount())
                .build();
    }
}
