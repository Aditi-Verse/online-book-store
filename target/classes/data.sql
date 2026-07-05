-- ==========================================
-- Online Bookstore - Sample Seed Data
-- ==========================================

-- Clean up any existing data safely (handled by Spring ddl-auto update, but let's insert safely)
-- Set SQL Safe Updates off or delete directly if tables exist
-- We'll write INSERT IGNORE or basic INSERTs since data.sql executes on application startup.

-- 1. Insert Categories
INSERT INTO categories (id, name, description, parent_id, active, created_at, updated_at) VALUES
(1, 'Fiction', 'Novels, stories and creative writing.', NULL, true, NOW(), NOW()),
(2, 'Science & Technology', 'Technical textbooks, engineering reference papers and computer guides.', NULL, true, NOW(), NOW()),
(3, 'Self-Help', 'Personal development, motivation and lifestyle guides.', NULL, true, NOW(), NOW()),
(4, 'Biography', 'Chronicles of real-life history makers.', NULL, true, NOW(), NOW()),
(5, 'Science Fiction', 'Speculative space exploration novels.', 1, true, NOW(), NOW());

-- 2. Insert Users (Note: passwords kept simple for mock check)
-- ID 1: Admin, ID 2 & 3: Customers
INSERT INTO users (id, first_name, last_name, username, email, password, phone, address, role, active, created_at, updated_at) VALUES
(1, 'System', 'Administrator', 'admin', 'admin@bookstore.com', 'admin123', '9998887770', 'Admin HQ, Tech City', 'ADMIN', true, NOW(), NOW()),
(2, 'John', 'Doe', 'johndoe', 'johndoe@email.com', 'password123', '8887776660', '123 Main St, Springfield', 'CUSTOMER', true, NOW(), NOW()),
(3, 'Alice', 'Smith', 'alice', 'alice@email.com', 'password123', '7776665550', '456 Elm St, Metropia', 'CUSTOMER', true, NOW(), NOW());

-- Pre-allocate Carts for Customers
INSERT INTO carts (id, user_id, created_at, updated_at) VALUES
(1, 2, NOW(), NOW()),
(2, 3, NOW(), NOW());

-- Pre-allocate Wishlists for Customers
INSERT INTO wishlists (id, user_id, created_at) VALUES
(1, 2, NOW()),
(2, 3, NOW());

-- 3. Insert Books
INSERT INTO books (id, title, author, isbn, description, price, discount_price, publisher, published_date, language, pages, cover_image_url, category_id, active, average_rating, total_reviews, created_at, updated_at) VALUES
(1, 'The Great Gatsby', 'F. Scott Fitzgerald', '9780743273565', 'Classic novel set in the Jazz Age on Long Island.', 12.99, 9.99, 'Scribner', '1925-04-10', 'English', 180, 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e', 1, true, 4.5, 2, NOW(), NOW()),
(2, 'Clean Code', 'Robert C. Martin', '9780132350884', 'A handbook of agile software craftsmanship.', 45.00, 39.99, 'Prentice Hall', '2008-08-11', 'English', 464, 'https://images.unsplash.com/photo-1532012197267-da84d127e765', 2, true, 5.0, 1, NOW(), NOW()),
(3, 'Atomic Habits', 'James Clear', '9780735211292', 'An easy and proven way to build good habits and break bad ones.', 27.00, 21.99, 'Avery', '2018-10-16', 'English', 320, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c', 3, true, 0.0, 0, NOW(), NOW()),
(4, 'Steve Jobs', 'Walter Isaacson', '9781451648539', 'The exclusive biography of Steve Jobs.', 35.00, 29.99, 'Simon & Schuster', '2011-10-24', 'English', 656, 'https://images.unsplash.com/photo-1506880018603-83d5b814b5a6', 4, true, 0.0, 0, NOW(), NOW()),
(5, 'Dune', 'Frank Herbert', '9780441172719', 'Epic space opera set on the desert planet Arrakis.', 15.99, 13.50, 'Chilton Books', '1965-06-01', 'English', 600, 'https://images.unsplash.com/photo-1497633762265-9d179a990aa6', 5, true, 0.0, 0, NOW(), NOW()),
(6, 'Introduction to Algorithms', 'Thomas H. Cormen', '9780262033848', 'Comprehensive introduction to modern computer algorithms.', 99.99, 89.99, 'MIT Press', '2009-07-31', 'English', 1292, 'https://images.unsplash.com/photo-1512820790803-83ca734da794', 2, true, 0.0, 0, NOW(), NOW()),
(7, 'The Hobbit', 'J.R.R. Tolkien', '9780007458424', 'Precursor to the Lord of the Rings series.', 14.99, NULL, 'George Allen & Unwin', '1937-09-21', 'English', 310, 'https://images.unsplash.com/photo-1541963463532-d68292c34b19', 1, true, 0.0, 0, NOW(), NOW()),
(8, 'Deep Work', 'Cal Newport', '9781455586691', 'Rules for focused success in a distracted world.', 28.00, 22.50, 'Grand Central Publishing', '2016-01-05', 'English', 304, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c', 3, true, 0.0, 0, NOW(), NOW());

-- 4. Insert Inventory for Books
INSERT INTO inventory (id, book_id, quantity, low_stock_threshold, updated_at) VALUES
(1, 1, 50, 5, NOW()),
(2, 2, 20, 5, NOW()),
(3, 3, 100, 10, NOW()),
(4, 4, 15, 5, NOW()),
(5, 5, 30, 5, NOW()),
(6, 6, 8, 3, NOW()),
(7, 7, 2, 5, NOW()),  -- Simulated Low Stock
(8, 8, 0, 5, NOW());  -- Simulated Out of Stock

-- 5. Insert Sample Reviews
INSERT INTO reviews (id, user_id, book_id, rating, title, comment, approved, created_at, updated_at) VALUES
(1, 2, 1, 4, 'Wonderful Classic', 'Deep atmosphere and beautifully written.', true, NOW(), NOW()),
(2, 3, 1, 5, 'Absolute Masterpiece', 'Must read for everyone. Fitzgerald at his peak!', true, NOW(), NOW()),
(3, 2, 2, 5, 'Unmatched quality guidelines', 'Completely reshaped how I write software code.', true, NOW(), NOW());
