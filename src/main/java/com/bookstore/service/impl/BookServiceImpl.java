package com.bookstore.service.impl;

import com.bookstore.dto.request.BookRequest;
import com.bookstore.dto.response.BookResponse;
import com.bookstore.entity.Book;
import com.bookstore.entity.Category;
import com.bookstore.entity.Inventory;
import com.bookstore.exception.BusinessException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CategoryRepository;
import com.bookstore.repository.InventoryRepository;
import com.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public BookResponse addBook(BookRequest bookRequest) {
        if (bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new BusinessException("Book with ISBN " + bookRequest.getIsbn() + " already exists");
        }

        Category category = categoryRepository.findById(bookRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + bookRequest.getCategoryId()));

        Book book = Book.builder()
                .title(bookRequest.getTitle())
                .author(bookRequest.getAuthor())
                .isbn(bookRequest.getIsbn())
                .description(bookRequest.getDescription())
                .price(bookRequest.getPrice())
                .discountPrice(bookRequest.getDiscountPrice())
                .publisher(bookRequest.getPublisher())
                .publishedDate(bookRequest.getPublishedDate())
                .language(bookRequest.getLanguage())
                .pages(bookRequest.getPages())
                .coverImageUrl(bookRequest.getCoverImageUrl())
                .category(category)
                .active(true)
                .build();

        Book savedBook = bookRepository.save(book);

        // Setup initial inventory quantity
        Inventory inventory = Inventory.builder()
                .book(savedBook)
                .quantity(bookRequest.getInitialStock())
                .lowStockThreshold(5)
                .build();
        inventoryRepository.save(inventory);

        return mapToResponse(savedBook, bookRequest.getInitialStock());
    }

    @Override
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        int stock = inventoryRepository.findByBookId(id)
                .map(Inventory::getQuantity)
                .orElse(0);
        return mapToResponse(book, stock);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest bookRequest) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        // Check unique ISBN constraint if it has changed
        if (!book.getIsbn().equals(bookRequest.getIsbn()) && bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new BusinessException("Book with ISBN " + bookRequest.getIsbn() + " already exists");
        }

        Category category = categoryRepository.findById(bookRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + bookRequest.getCategoryId()));

        book.setTitle(bookRequest.getTitle());
        book.setAuthor(bookRequest.getAuthor());
        book.setIsbn(bookRequest.getIsbn());
        book.setDescription(bookRequest.getDescription());
        book.setPrice(bookRequest.getPrice());
        book.setDiscountPrice(bookRequest.getDiscountPrice());
        book.setPublisher(bookRequest.getPublisher());
        book.setPublishedDate(bookRequest.getPublishedDate());
        book.setLanguage(bookRequest.getLanguage());
        book.setPages(bookRequest.getPages());
        book.setCoverImageUrl(bookRequest.getCoverImageUrl());
        book.setCategory(category);

        Book updatedBook = bookRepository.save(book);

        // Update inventory quantity if sent
        int stock = inventoryRepository.findByBookId(id)
                .map(inv -> {
                    if (bookRequest.getInitialStock() > 0) {
                        inv.setQuantity(bookRequest.getInitialStock());
                        inventoryRepository.save(inv);
                        return bookRequest.getInitialStock();
                    }
                    return inv.getQuantity();
                })
                .orElse(0);

        return mapToResponse(updatedBook, stock);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        
        // Soft delete or Hard delete (we will do hard delete for simple clean, 
        // cascade rules or orphans will be processed accordingly, but to be safe we delete inventory first)
        inventoryRepository.findByBookId(id).ifPresent(inventoryRepository::delete);
        bookRepository.delete(book);
    }

    @Override
    public Page<BookResponse> getAllBooks(String search, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        Specification<Book> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                Predicate titlePredicate = cb.like(cb.lower(root.get("title")), searchPattern);
                Predicate authorPredicate = cb.like(cb.lower(root.get("author")), searchPattern);
                Predicate isbnPredicate = cb.like(cb.lower(root.get("isbn")), searchPattern);
                predicates.add(cb.or(titlePredicate, authorPredicate, isbnPredicate));
            }

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }

            if (minPrice != null) {
                predicates.add(cb.ge(root.get("price"), minPrice));
            }

            if (maxPrice != null) {
                predicates.add(cb.le(root.get("price"), maxPrice));
            }

            predicates.add(cb.equal(root.get("active"), true));

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Book> booksPage = bookRepository.findAll(spec, pageable);
        return booksPage.map(book -> {
            int stock = inventoryRepository.findByBookId(book.getId())
                    .map(Inventory::getQuantity)
                    .orElse(0);
            return mapToResponse(book, stock);
        });
    }

    private BookResponse mapToResponse(Book book, int stockQuantity) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .description(book.getDescription())
                .price(book.getPrice())
                .discountPrice(book.getDiscountPrice())
                .publisher(book.getPublisher())
                .publishedDate(book.getPublishedDate())
                .language(book.getLanguage())
                .pages(book.getPages())
                .coverImageUrl(book.getCoverImageUrl())
                .categoryId(book.getCategory().getId())
                .categoryName(book.getCategory().getName())
                .stockQuantity(stockQuantity)
                .averageRating(book.getAverageRating())
                .totalReviews(book.getTotalReviews())
                .active(book.isActive())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }
}
