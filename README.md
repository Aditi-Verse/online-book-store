# Online Bookstore RESTful Backend API

Production-ready Bookstore Backend built with **Java 21/25**, **Spring Boot 3.3.0**, **Hibernate**, **Spring Data JPA**, and **MySQL**.

## Technology Stack & Features
- **Layered Architecture**: Controller, Service, Repository, Entity, DTO, Exception Handler.
- **9 Core Modules**: User Management, Book Catalog, Category Taxonomy (Self-referencing tree), Shopping Cart, Orders checkout, Mock Payments simulation, Wishlist, Reviews & Ratings (dynamic rating metric recalculation), and Inventory Stock warnings.
- **Custom Access Control (RBAC)**: Role-based authorization headers (`X-User-Id` & `X-User-Role` - ADMIN/CUSTOMER) simulated without Spring Security/JWT weight.
- **API Documentation**: Interactive Swagger OpenAPI UI integration.
- **Comprehensive Seeding**: Fully populated `data.sql` script containing books, categorizations, inventories, ratings and credentials.

---

## Getting Started

### 1. Prerequisites
- **Java Development Kit (JDK 21 or 25)** installed.
- **Apache Maven 3.x** installed.
- **MySQL Database Server** running.

### 2. Database Configuration
Create a database named `bookstore_db` or let Spring Boot automatically create it.
Update `src/main/resources/application.properties` username and password to fit your local environment details:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bookstore_db?createDatabaseIfNotExist=true&useSSL=false
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### 3. Run the Application
In your project directory, build and launch the application:
```bash
mvn clean package
mvn spring-boot:run
```

The application will start on port `8080` with context path `/api`.

---

## API Documentation (Swagger UI)
Visit the interactive Swagger UI directly in your browser:
**[http://localhost:8080/api/swagger-ui.html](http://localhost:8080/api/swagger-ui.html)**

---

## Simulated Authentication Headers
For secure endpoints, configure the following custom headers in your request tool:
- **`X-User-Id`**: DB Primary ID of the user (e.g. `2` for John Doe).
- **`X-User-Role`**: Access level string (`ADMIN` or `CUSTOMER`).

*Example customer headers request:*
```http
GET /api/cart
X-User-Id: 2
X-User-Role: CUSTOMER
```

---

## Seed Data Accounts
The database is auto-seeded on startup with these accounts:
- **Admin**:
  - Username: `admin` | Password: `admin123`
  - Headers: `X-User-Role: ADMIN`
- **Customer**:
  - Username: `johndoe` | Password: `password123`
  - Headers: `X-User-Id: 2` & `X-User-Role: CUSTOMER`
