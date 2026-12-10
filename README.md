# E-Commerce REST API

[![Java CI with Maven](https://github.com/satish-singh-1/ecommerce-project/actions/workflows/ci.yml/badge.svg)](https://github.com/satish-singh-1/ecommerce-project/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-21-orange.svg?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen.svg?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-blue.svg?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1.svg?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![OpenAPI](https://img.shields.io/badge/Swagger-OpenAPI%203-85EA2D.svg?logo=swagger&logoColor=black)](https://springdoc.org/)

A production-structured **E-Commerce Backend REST API** built with **Java 21** and **Spring Boot 3.5.16**. It provides stateless JWT authentication with refresh-token rotation, role-based access control (`ROLE_USER` / `ROLE_ADMIN`), dynamic product search, shopping cart & inventory management, coupon discounts, order lifecycle & cancellation, payment processing, reviews, wishlists, in-app notifications, and an admin analytics dashboard.

> Detailed module internals, schema tables, and data-flow diagrams are available in [`e-commers/implementation.md`](e-commers/implementation.md).

---

## Key Features

- **Authentication & Security**
  - Stateless JWT Bearer authentication (`jjwt 0.12.7`) with `@EnableMethodSecurity` (`@PreAuthorize`)
  - Refresh-token rotation (`POST /api/auth/refresh`) and server-side logout (`POST /api/auth/logout`)
  - BCrypt password hashing and ownership enforcement across user-scoped resources
- **Catalog & Dynamic Search**
  - Category and Product CRUD with admin-protected write endpoints
  - Paginated & sortable product listing (`GET /api/products?page=0&size=10&sortBy=id&sortDir=asc`)
  - Multi-criteria dynamic filtering via JPA `Specification` (`name`, `categoryId`, `minPrice`, `maxPrice`, `active`)
- **Cart, Coupons & Inventory**
  - JWT-derived per-user cart with active-product and real-time stock validation
  - Coupon engine supporting `PERCENTAGE` (with max cap) and `FIXED_AMOUNT` discounts, minimum order thresholds, expiry dates, and usage limits
  - Automatic stock decrement on checkout and stock restoration (+ refund status) on cancellation
- **Orders, Payments & Notifications**
  - Complete order lifecycle (`PENDING -> CONFIRMED -> PROCESSING -> SHIPPED -> DELIVERED` / `CANCELLED`)
  - Order payment processing (`COD`, `UPI`, `CARD`) with duplicate-payment & cancelled-order guards
  - Automatic in-app notifications triggered on order placement, status changes, cancellations, and payments
- **Customer Engagement & Admin Analytics**
  - Product reviews & ratings (1–5 stars, one review per user per product) and personal wishlists
  - Admin dashboard (`/api/admin/dashboard`) powered by database aggregate queries
  - Unified `ApiResponse<T>` envelope, Bean Validation (`@Valid`), and centralized `GlobalExceptionHandler`

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 21 |
| Framework | Spring Boot `3.5.16` (Web, Security, Data JPA, Validation, Actuator) |
| Authentication | JWT (`io.jsonwebtoken:jjwt` `0.12.7`) + Refresh Tokens |
| Database | MySQL `8.x` (Runtime) · H2 In-Memory (Test) |
| Mapping & Boilerplate | ModelMapper `3.2.4` · Lombok |
| API Documentation | Springdoc OpenAPI / Swagger UI `2.8.9` |
| Build & Testing | Maven Wrapper (`mvnw`) · JUnit 5 · Mockito · MockMvc |

---

## Architecture & Project Structure

```text
ecommerce-project/
└── e-commers/
    ├── pom.xml
    ├── .env.example
    ├── implementation.md
    └── src/
        ├── main/
        │   ├── java/e_commerce/com/
        │   │   ├── admin/          # Admin dashboard statistics
        │   │   ├── auth/           # Register, login, refresh-token rotation, logout
        │   │   ├── cart/           # User shopping cart & stock checks
        │   │   ├── category/       # Product categories
        │   │   ├── common/         # BaseEntity, enums, exceptions, ApiResponse, utils
        │   │   ├── config/         # SecurityConfig, SwaggerConfig, ModelMapperConfig
        │   │   ├── coupon/         # Discount coupons & validation
        │   │   ├── notification/   # In-app user notifications
        │   │   ├── order/          # Checkout, stock management, order tracking & cancel
        │   │   ├── payment/        # Payment processing & order payment lookup
        │   │   ├── product/        # Catalog CRUD & JPA Specification search
        │   │   ├── review/         # Product reviews & star ratings
        │   │   ├── security/       # JWT filter, JWT service, UserDetailsService
        │   │   ├── user/           # Profile & admin user management
        │   │   └── wishlist/       # Saved products
        │   └── resources/
        │       ├── application.properties
        │       ├── application-dev.properties
        │       └── application-prod.properties
        └── test/                   # Unit tests, context test & MockMvc E2E test (H2)
```

---

## Getting Started

### Prerequisites

- **Java 21+**
- **MySQL 8.x** (only required for running the application; tests run in-memory on H2)
- **Maven 3.x** (or use the included `./mvnw` / `mvnw.cmd` wrapper)

### 1. Clone the Repository

```bash
git clone https://github.com/satish-singh-1/ecommerce-project.git
cd ecommerce-project/e-commers
```

### 2. Configure Environment Variables

Copy `.env.example` to `.env` (or export the variables in your shell):

```properties
DB_URL=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your_password_here

JWT_SECRET=your-very-long-and-secure-jwt-secret-key-here-256-bits
JWT_EXPIRATION=86400000
```

> By default, `spring.profiles.active=dev` is enabled (`show-sql=true`, `ddl-auto=update`). Switch to `prod` (`--spring.profiles.active=prod`) for production (`show-sql=false`, `ddl-auto=validate`).

### 3. Run the Application

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

### 4. Run with Docker Compose (Optional)

Launch MySQL 8.4 and the API together without installing MySQL locally:

```bash
cd e-commers
docker compose up --build
```

### 5. Explore API Docs & Health

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/api-docs`
- **Actuator Health:** `http://localhost:8080/actuator/health`

---

## API Overview

> All endpoints except `/api/auth/**`, Swagger UI, and `/actuator/health` & `/actuator/info` require `Authorization: Bearer <access_token>`.

| Module | Base Path | Key Endpoints | Access |
|--------|-----------|---------------|--------|
| **Auth** | `/api/auth` | `POST /register`, `POST /login`, `POST /refresh`, `POST /logout` | Public |
| **Users** | `/api/users` | `GET /profile` (Auth) · `POST /`, `GET /` (Admin) | Auth / Admin |
| **Categories** | `/api/categories` | `GET /`, `GET /{id}` (Auth) · `POST`, `PUT`, `DELETE` (Admin) | Auth / Admin |
| **Products** | `/api/products` | `GET /` (Paginated), `GET /{id}`, `POST /search` · `POST/PUT/DELETE` (Admin) | Auth / Admin |
| **Cart** | `/api/cart` | `POST /`, `GET /`, `PUT /{productId}?quantity=N`, `DELETE /{productId}`, `DELETE /` | Authenticated |
| **Coupons** | `/api/coupons` | `GET /validate?code=&orderAmount=` (Auth) · `POST`, `GET`, `DELETE /{id}` (Admin) | Auth / Admin |
| **Orders** | `/api/orders` | `POST /create`, `GET /{orderId}`, `GET /my`, `PUT /{orderId}/cancel` · `GET /all`, `PUT /{orderId}/status` (Admin) | Auth / Admin |
| **Payments** | `/api/payments` | `POST /`, `GET /order/{orderId}` (Owner/Admin) · `GET /` (Admin) | Auth / Admin |
| **Wishlist** | `/api/wishlist` | `POST /`, `GET /`, `DELETE /{productId}` | Authenticated |
| **Reviews** | `/api/reviews` | `POST /`, `GET /product/{productId}`, `GET /my-reviews`, `PUT /{reviewId}`, `DELETE /{reviewId}` | Authenticated |
| **Notifications** | `/api/notifications` | `GET /` (Paginated), `GET /unread`, `PATCH /{id}/read`, `PATCH /read-all` | Authenticated |
| **Admin** | `/api/admin` | `GET /dashboard` | Admin |

---

## Running Tests

The test suite uses an **H2 in-memory database** (`src/test/resources/application.properties`), so no external MySQL setup is needed to run tests:

```bash
# Linux / macOS
./mvnw clean test

# Windows
.\mvnw.cmd clean test
```

Includes **32 tests** across unit test suites (`AuthService`, `ProductService`, `CartService`, `CouponService`, `OrderService`, `PaymentService`, `NotificationService`), Spring context loading, and end-to-end `MockMvc` integration testing.

---

## Contributing & Security

- Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a Pull Request.
- For security vulnerabilities, please review [SECURITY.md](SECURITY.md).

---

## License

This project is licensed under the [MIT License](LICENSE).

---

## Author

**Satish Kumar Singh** — [@satish-singh-1](https://github.com/satish-singh-1)
