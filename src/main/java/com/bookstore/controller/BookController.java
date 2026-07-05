package com.bookstore.controller;

import com.bookstore.dto.request.BookRequest;
import com.bookstore.dto.response.BookResponse;
import com.bookstore.service.BookService;
import com.bookstore.util.ApiResponse;
import com.bookstore.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "Book Management", description = "Endpoints for listing, filtering, searching and managing catalogs")
public class BookController {

    private final BookService bookService;
    private final AuthUtil authUtil;

    @GetMapping
    @Operation(summary = "List books with filters", description = "Provides pagination, sorting, matching keyword search, categories, and price ranges.")
    public ResponseEntity<ApiResponse<Page<BookResponse>>> getAllBooks(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BookResponse> result = bookService.getAllBooks(search, categoryId, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(ApiResponse.success("Books catalog retrieved", result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed book record", description = "Retrieves complete book attributes alongside current stock status.")
    public ResponseEntity<ApiResponse<BookResponse>> getBookById(@PathVariable Long id) {
        BookResponse response = bookService.getBookById(id);
        return ResponseEntity.ok(ApiResponse.success("Book details retrieved successfully", response));
    }

    @PostMapping
    @Operation(summary = "Add a new book", description = "Inserts a new book record into the system and configures inventory stock. Admin only.")
    public ResponseEntity<ApiResponse<BookResponse>> addBook(
            @Valid @RequestBody BookRequest bookRequest,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        BookResponse response = bookService.addBook(bookRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Book added successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update book attributes", description = "Edits metadata, category links, pricing and initial stocks. Admin only.")
    public ResponseEntity<ApiResponse<BookResponse>> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest bookRequest,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        BookResponse response = bookService.updateBook(id, bookRequest);
        return ResponseEntity.ok(ApiResponse.success("Book updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove a book", description = "Performs hard-delete of the catalog book and clears its inventory representation. Admin only.")
    public ResponseEntity<ApiResponse<String>> deleteBook(
            @PathVariable Long id,
            @RequestHeader(value = AuthUtil.USER_ROLE_HEADER, required = false) String headerUserRole) {

        authUtil.validateAdmin(headerUserRole);
        bookService.deleteBook(id);
        return ResponseEntity.ok(ApiResponse.success("Book deleted successfully"));
    }
}
