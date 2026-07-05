package com.bookstore.service;

import com.bookstore.dto.request.BookRequest;
import com.bookstore.dto.response.BookResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface BookService {
    BookResponse addBook(BookRequest bookRequest);
    BookResponse getBookById(Long id);
    BookResponse updateBook(Long id, BookRequest bookRequest);
    void deleteBook(Long id);
    Page<BookResponse> getAllBooks(String search, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
}
