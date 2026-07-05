package com.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Online Bookstore API - Spring Boot Application Entry Point
 *
 * Modules:
 *   - User Management
 *   - Book Management
 *   - Category Management
 *   - Shopping Cart
 *   - Orders
 *   - Payments
 *   - Wishlist
 *   - Reviews and Ratings
 *   - Inventory Management
 *
 * @author Bookstore Dev Team
 * @version 1.0.0
 */
@SpringBootApplication
public class BookstoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookstoreApplication.class, args);
    }
}
