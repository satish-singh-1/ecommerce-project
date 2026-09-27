# E-Commerce REST API — Implementation Documentation

> **Stack:** Java 21 · Spring Boot 3.5.16 · Spring Security · JWT · JPA/Hibernate · MySQL · Lombok · Swagger/OpenAPI

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Technology Stack](#2-technology-stack)
3. [Project Structure](#3-project-structure)
4. [Architecture & Design Patterns](#4-architecture--design-patterns)
5. [Database Schema](#5-database-schema)
6. [Module Breakdown](#6-module-breakdown)
7. [Security Implementation](#7-security-implementation)
8. [Common / Shared Components](#8-common--shared-components)
9. [Configuration](#9-configuration)
10. [Full API Reference](#10-full-api-reference)
11. [Data Flow Diagrams](#11-data-flow-diagrams)
12. [Enums Reference](#12-enums-reference)
13. [DTOs Reference](#13-dtos-reference)
14. [Setup & Running](#14-setup--running)
15. [Known Limitations & Future Improvements](#15-known-limitations--future-improvements)

---

## 1. Project Overview

This is a **full-featured e-commerce REST API** built with Spring Boot. It supports the complete lifecycle of an online shopping platform:

- User registration and JWT-based authentication
- Product catalog with categories and dynamic search/filter
- Shopping cart management
- Order placement and status tracking
- Wishlist management
- Product reviews and ratings
- Payment recording
- In-app notifications
- Admin dashboard with business metrics

All endpoints (except `/api/auth/**`) are **protected by JWT Bearer token authentication**.

---

## 2. Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Language | Java | 21 |
| Framework | Spring Boot | 3.5.16 |
| Security | Spring Security + JWT (jjwt) | 0.12.7 |
| Persistence | Spring Data JPA + Hibernate | (boot-managed) |
| Database | MySQL | 8.x |
| Build Tool | Maven | 3.x |
| Code Generation | Lombok | (latest) |
| API Docs | Springdoc OpenAPI (Swagger UI) | 2.8.9 |
| Object Mapping | ModelMapper | 3.2.4 |
| Validation | Spring Boot Starter Validation | (boot-managed) |
| Dev Tools | Spring Boot DevTools | (boot-managed) |
| Monitoring | Spring Boot Actuator | (boot-managed) |

---

## 3. Project Structure

```
e-commers/
└── src/
    └── main/
        ├── java/
        │   └── e_commerce/
        │       └── com/
        │           ├── ECommersApplication.java
        │           ├── DuplicateResourceException.java  (legacy)
        │           ├── admin/
        │           │   ├── controller/AdminController.java
        │           │   ├── dto/DashboardResponse.java
        │           │   └── service/AdminService.java
        │           │              AdminServiceImpl.java
        │           ├── auth/
        │           │   ├── controller/AuthController.java
        │           │   ├── dto/LoginRequest.java
        │           │   │       LoginResponse.java
        │           │   │       RegisterRequest.java
        │           │   │       RegisterResponse.java
        │           │   └── service/AuthService.java
        │           │              AuthServiceImpl.java
        │           ├── cart/
        │           │   ├── controller/CartController.java
        │           │   ├── dto/AddToCartRequest.java
        │           │   │       CartItemResponse.java
        │           │   │       CartRequest.java
        │           │   │       CartResponse.java
        │           │   ├── entity/Cart.java, CartItem.java
        │           │   ├── repository/CartRepository.java
        │           │   │             CartItemRepository.java
        │           │   └── service/CartService.java
        │           │              CartServiceImpl.java
        │           ├── category/
        │           │   ├── controller/CategoryController.java
        │           │   ├── dto/(CategoryRequest, CategoryResponse)
        │           │   ├── entity/Category.java
        │           │   ├── repository/CategoryRepository.java
        │           │   └── service/CategoryService.java
        │           │              CategoryServiceImpl.java
        │           ├── common/
        │           │   ├── enums/CouponType.java, NotificationType.java
        │           │   │         OrderStatus.java, PaymentMethod.java
        │           │   │         PaymentStatus.java, Role.java
        │           │   ├── exception/BadRequestException.java
        │           │   │             DuplicateResourceException.java
        │           │   │             GlobalExceptionHandler.java
        │           │   │             ResourceNotFoundException.java
        │           │   │             UnauthorizedException.java
        │           │   ├── response/ApiResponse.java
        │           │   └── util/AppConstants.java, SecurityUtils.java
        │           ├── config/
        │           │   ├── ModelMapperConfig.java
        │           │   ├── SecurityConfig.java
        │           │   └── SwaggerConfig.java
        │           ├── notification/
        │           │   ├── controller/NotificationController.java
        │           │   ├── dto/NotificationResponse.java
        │           │   ├── entity/Notification.java
        │           │   ├── repository/NotificationRepository.java
        │           │   └── service/NotificationService.java
        │           │              NotificationServiceImpl.java
        │           ├── order/
        │           │   ├── controller/OrderController.java
        │           │   ├── dto/OrderItemRequest.java, OrderItemResponse.java
        │           │   │       OrderRequest.java, OrderResponse.java
        │           │   ├── entity/Order.java, OrderItem.java
        │           │   ├── repository/OrderRepository.java
        │           │   │             OrderItemRepository.java
        │           │   └── service/OrderService.java
        │           │              OrderServiceImpl.java
        │           ├── pement/                       (payment module - typo in pkg name)
        │           │   ├── controller/PaymentController.java
        │           │   ├── dto/PaymentRequest.java, PaymentResponse.java
        │           │   ├── entity/Payment.java
        │           │   ├── repository/PaymentRepository.java
        │           │   └── service/PaymentService.java
        │           │              PaymentServiceImpl.java
        │           ├── product/
        │           │   ├── controller/ProductController.java
        │           │   ├── dto/ProductRequest.java, ProductResponse.java
        │           │   │       ProductSearchRequest.java
        │           │   ├── entity/Product.java
        │           │   ├── repository/ProductRepository.java
        │           │   ├── service/ProductService.java
        │           │   │           ProductServiceImpl.java
        │           │   └── specification/ProductSpecification.java
        │           ├── review/
        │           │   ├── controller/ReviewController.java
        │           │   ├── dto/ReviewRequest.java, ReviewResponse.java
        │           │   ├── entity/Review.java
        │           │   ├── repository/ReviewRepository.java
        │           │   └── service/ReviewService.java
        │           │              ReviewServiceImpl.java
        │           ├── security/
        │           │   ├── jwt/JwtAuthenticationEntryPoint.java
        │           │   │       JwtFilter.java
        │           │   │       JwtService.java
        │           │   └── service/CustomUserDetailsService.java
        │           ├── user/
        │           │   ├── controller/UserController.java
        │           │   ├── dto/UserRequest.java, UserResponse.java
        │           │   ├── entity/User.java
        │           │   ├── repository/UserRepository.java
        │           │   └── service/UserService.java
        │           │              UserServiceImpl.java
        │           ├── util/Constants.java, PasswordUtil.java
        │           └── wishlist/
        │               ├── controller/WishlistController.java
        │               ├── dto/WishlistRequest.java, WishlistResponse.java
        │               ├── entity/Wishlist.java
        │               ├── repository/WishlistRepository.java
        │               └── service/WishlistService.java
        │                          WishlistServiceImpl.java
        └── resources/
            └── application.properties
```

---

## 4. Architecture & Design Patterns

### Layered Architecture

```
HTTP Request
     ↓
┌─────────────────────────────────────────┐
│  Controller Layer (@RestController)     │  ← HTTP in/out, routing
├─────────────────────────────────────────┤
│  Service Layer (Interface + Impl)       │  ← Business logic
├─────────────────────────────────────────┤
│  Repository Layer (JpaRepository)      │  ← Data access
├─────────────────────────────────────────┤
│  Entity Layer (@Entity)                │  ← DB mapping
└─────────────────────────────────────────┘
     ↓
  MySQL Database
```

### Patterns Used

| Pattern | Where |
|---------|-------|
| Repository Pattern | All `*Repository` interfaces extend `JpaRepository` |
| Service Layer Pattern | `*Service` interface + `*ServiceImpl` class |
| DTO Pattern | Separate Request/Response objects from JPA entities |
| Builder Pattern | Lombok `@Builder` on entities and response DTOs |
| Strategy / Specification Pattern | `ProductSpecification` + `JpaSpecificationExecutor` |
| Filter Chain Pattern | `JwtFilter extends OncePerRequestFilter` |
| Global Exception Handling | `@RestControllerAdvice` on `GlobalExceptionHandler` |

---

## 5. Database Schema

### Entity Relationship Overview

```
User ──(1:1)── Cart ──(1:N)── CartItem ──(N:1)── Product ──(N:1)── Category
 │                                                   │
 │──(1:N)── Order ──(1:N)── OrderItem ──(N:1)────────┘
 │             └──(1:1)── Payment
 │
 │──(1:N)── Wishlist ──(N:1)── Product
 │
 │──(1:N)── Review ──(N:1)── Product
 │
 └──(1:N)── Notification
```

### Tables

#### `users`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| name | VARCHAR | NOT NULL |
| email | VARCHAR | NOT NULL, UNIQUE |
| password | VARCHAR | NOT NULL (BCrypt hash) |
| role | VARCHAR | NOT NULL (ROLE_USER / ROLE_ADMIN) |

#### `categories`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| name | VARCHAR | NOT NULL, UNIQUE |
| description | VARCHAR(500) | nullable |
| active | BOOLEAN | nullable |

#### `products`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| name | VARCHAR | NOT NULL |
| description | VARCHAR(1000) | nullable |
| price | DECIMAL | NOT NULL |
| stock | INT | NOT NULL |
| image_url | VARCHAR | nullable |
| active | BOOLEAN | nullable |
| category_id | BIGINT | FK → categories, NOT NULL |

#### `carts`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | FK → users, UNIQUE |

#### `cart_items`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| cart_id | BIGINT | FK → carts |
| product_id | BIGINT | FK → products |
| quantity | INT | |
| price | DECIMAL | |

#### `orders`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| order_number | VARCHAR | NOT NULL, UNIQUE |
| user_id | BIGINT | FK → users, NOT NULL |
| total_amount | DECIMAL | NOT NULL |
| order_status | VARCHAR | Enum (PENDING/CONFIRMED/PROCESSING/SHIPPED/DELIVERED/CANCELLED) |
| payment_status | VARCHAR | Enum (PENDING/PAID/FAILED/REFUNDED) |
| shipping_address | VARCHAR | nullable |
| order_date | DATETIME | @PrePersist auto-set |

#### `order_items`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| order_id | BIGINT | FK → orders |
| product_id | BIGINT | FK → products |
| quantity | INT | |
| price | DECIMAL | price at time of order |
| subtotal | DECIMAL | price × quantity |

#### `wishlists`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | FK → users, NOT NULL |
| product_id | BIGINT | FK → products, NOT NULL |
| created_at | DATETIME | @PrePersist auto-set |

#### `reviews`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | FK → users, NOT NULL |
| product_id | BIGINT | FK → products, NOT NULL |
| rating | INT | 1–5 |
| comment | VARCHAR(1000) | nullable |
| created_at | DATETIME | @PrePersist auto-set |

#### `payments`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| order_id | BIGINT | FK → orders, UNIQUE |
| amount | DECIMAL | NOT NULL |
| payment_method | VARCHAR | Enum (COD/UPI/CARD) |
| payment_status | VARCHAR | Enum (PENDING/PAID/FAILED/REFUNDED) |
| transaction_id | VARCHAR | nullable |
| payment_date | DATETIME | @PrePersist auto-set |

#### `notifications`
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | FK → users, NOT NULL |
| message | VARCHAR | NOT NULL |
| type | VARCHAR | Enum (ORDER_PLACED/ORDER_CONFIRMED/ORDER_SHIPPED/ORDER_DELIVERED) |
| is_read | BOOLEAN | default false |
| created_at | DATETIME | @PrePersist auto-set |

---

## 6. Module Breakdown

### 6.1 Auth Module

**Package:** `e_commerce.com.auth`  
**Purpose:** User registration and login with JWT token issuance.

#### Flow: Registration
```
POST /api/auth/register
  → check duplicate email (existsByEmail)
  → BCrypt encode password
  → save User with ROLE_USER
  → return RegisterResponse (201 Created)
```

#### Flow: Login
```
POST /api/auth/login
  → findByEmail
  → passwordEncoder.matches()
  → jwtService.generateToken(user)
  → return LoginResponse { token: "eyJ..." } (200 OK)
```

---

### 6.2 User Module

**Package:** `e_commerce.com.user`  
**Purpose:** User profile creation (also used internally for auth).

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/users` | POST | Create user |
| `/api/users/profile` | GET | Get authenticated user profile |

---

### 6.3 Category Module

**Package:** `e_commerce.com.category`  
**Purpose:** Product category CRUD management.

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/categories` | POST | Create category |
| `/api/categories` | GET | Get all categories |
| `/api/categories/{id}` | GET | Get category by ID |
| `/api/categories/{id}` | PUT | Update category |
| `/api/categories/{id}` | DELETE | Delete category |

---

### 6.4 Product Module

**Package:** `e_commerce.com.product`  
**Purpose:** Full product CRUD + dynamic search using JPA Specifications.

#### Dynamic Search (`ProductSpecification`)
Builds a dynamic `WHERE` clause from `ProductSearchRequest`:
- `name` → `LIKE %name%` (case-insensitive)
- `categoryId` → exact match on `category.id`
- `minPrice` → `price >= minPrice`
- `maxPrice` → `price <= maxPrice`
- `active` → exact boolean match

All predicates are combined with AND.  
`ProductRepository` extends both `JpaRepository` and `JpaSpecificationExecutor`.

---

### 6.5 Cart Module

**Package:** `e_commerce.com.cart`  
**Purpose:** Per-user shopping cart with quantity management.

#### Business Rules
- One cart per user (UNIQUE constraint on `cart.user_id`)
- Adding a product already in cart **merges quantity** (no duplicates)
- Setting quantity ≤ 0 **removes** the cart item
- `clearCart()` removes all items but keeps the cart record

---

### 6.6 Order Module

**Package:** `e_commerce.com.order`  
**Purpose:** Order placement from cart, tracking, and admin status updates.

#### Order Creation Flow
```
POST /api/orders/create
  1. getCurrentUser() from SecurityContext
  2. find cart for user
  3. validate cart is not empty
  4. create Order (orderNumber = "ORD-" + UUID, status = PENDING)
  5. for each CartItem → create OrderItem (price × qty = subtotal)
  6. sum all subtotals → order.totalAmount
  7. save order
  8. clear cart items
  9. return OrderResponse
```

#### Order Status Lifecycle
```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                                            → CANCELLED
```

---

### 6.7 Wishlist Module

**Package:** `e_commerce.com.wishlist`  
**Purpose:** Per-user product save-for-later list.

#### Business Rules
- Duplicate check: same user + product → `BadRequestException`
- Remove is by `productId` (not wishlistId)
- All operations use `SecurityContextHolder` to get current user

---

### 6.8 Review Module

**Package:** `e_commerce.com.review`  
**Purpose:** Product reviews and star ratings (1–5) by authenticated users.

#### Business Rules
- **One review per user per product** (enforced in service layer)
- Rating must be between 1 and 5 (validated in service)
- Only the **owner** can update or delete their review
- `@PrePersist` auto-sets `createdAt`

---

### 6.9 Payment Module

**Package:** `e_commerce.com.pement` *(typo — should be `payment`)*  
**Purpose:** Records payment for an order and updates order's payment status.

#### Payment Flow
```
POST /api/payments
  1. find Order by orderId
  2. check no existing payment (prevents double-payment)
  3. create Payment (status = PAID)
  4. order.setPaymentStatus(PAID) → save order (side effect)
  5. return PaymentResponse
```

Supported payment methods: `COD`, `UPI`, `CARD`

---

### 6.10 Notification Module

**Package:** `e_commerce.com.notification`  
**Purpose:** In-app notifications for users (order events).

#### Public API for Other Services
```java
// Other services can inject NotificationService and send notifications:
notificationService.sendNotification(user, "Order placed!", NotificationType.ORDER_PLACED);
```

#### Notification Types
| Type | Trigger Event |
|------|--------------|
| ORDER_PLACED | User places order |
| ORDER_CONFIRMED | Admin confirms order |
| ORDER_SHIPPED | Admin marks shipped |
| ORDER_DELIVERED | Admin marks delivered |

---

### 6.11 Admin Module

**Package:** `e_commerce.com.admin`  
**Purpose:** Dashboard statistics aggregated from all repositories.

#### Dashboard Metrics
| Metric | Calculation |
|--------|-------------|
| totalUsers | `userRepository.count()` |
| totalProducts | `productRepository.count()` |
| totalOrders | `orderRepository.count()` |
| totalCategories | `categoryRepository.count()` |
| totalRevenue | Sum of `totalAmount` where `paymentStatus = PAID` |
| pendingOrders | Count where `orderStatus = PENDING` |
| deliveredOrders | Count where `orderStatus = DELIVERED` |

---

## 7. Security Implementation

### Overview
Stateless JWT-based authentication with Spring Security. No sessions. Token is passed in `Authorization: Bearer <token>` header.

### Key Components

#### `JwtService`
- Generates HMAC-SHA256 signed JWTs
- Token validity: **24 hours** (`86400000ms`)
- Subject: user's email address
- Methods: `generateToken()`, `extractEmail()`, `isTokenValid()`

#### `JwtFilter` (OncePerRequestFilter)
```
Every Request → read Authorization header
             → strip "Bearer " prefix
             → validate token (isTokenValid)
             → extract email
             → load UserDetails from DB
             → set Authentication in SecurityContextHolder
             → proceed to controller
```

#### `CustomUserDetailsService`
- Implements Spring's `UserDetailsService`
- Loads user by email from DB
- Builds `UserDetails` with email, hashed password, and role authority

#### `SecurityConfig`
- CSRF: **disabled**
- Session: **STATELESS**
- Public: `/api/auth/**`
- Protected: all other endpoints
- Auth failure handler: `JwtAuthenticationEntryPoint` (returns 401 JSON)

#### Current User Pattern (Used Across All Services)
```java
private User getCurrentUser() {
    String email = SecurityContextHolder.getContext()
                       .getAuthentication().getName();
    return userRepository.findByEmail(email)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
}
```

---

## 8. Common / Shared Components

### `ApiResponse<T>` — Standard Response Wrapper
```json
{
  "success": true,
  "message": "Product created successfully",
  "data": { "id": 1, "name": "Laptop", ... }
}
```

### Exception Hierarchy

| Class | HTTP Status | Usage |
|-------|-------------|-------|
| `ResourceNotFoundException` | 404 | Entity not found in DB |
| `BadRequestException` | 400 | Business rule violated, invalid input |
| `UnauthorizedException` | 401 | Wrong credentials |
| `DuplicateResourceException` | 409 | Duplicate record attempt |

### `GlobalExceptionHandler`
`@RestControllerAdvice` that catches all custom exceptions and returns:
```json
{
  "success": false,
  "message": "Product not found",
  "data": null
}
```

### `AppConstants`
```java
SUCCESS = "Success"
FAILED = "Failed"
DEFAULT_PAGE_NUMBER = 0
DEFAULT_PAGE_SIZE = 10
```

### `SecurityUtils`
```java
SecurityUtils.getCurrentUserEmail()  // from SecurityContextHolder
SecurityUtils.isAuthenticated()
```

---

## 9. Configuration

### `application.properties`
```properties
spring.application.name=e-commers

# Database (update credentials before running)
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Swagger
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html

# Actuator
management.endpoints.web.exposure.include=health,info
```

### `ModelMapperConfig`
Registers a `ModelMapper` Spring bean for object-to-object mapping.

### `SwaggerConfig`
- Configures OpenAPI title "E-Commerce API"
- Adds global JWT Bearer security scheme
- The lock icon in Swagger UI covers all endpoints

---

## 10. Full API Reference

> ✅ = Requires `Authorization: Bearer <token>` header | ❌ = Public

### Auth
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/auth/register` | ❌ | Register new user |
| POST | `/api/auth/login` | ❌ | Login, receive JWT token |

### Users
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/users` | ✅ | Create user |
| GET | `/api/users/profile` | ✅ | Get my profile |

### Categories
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/categories` | ✅ | Create category |
| GET | `/api/categories` | ✅ | Get all categories |
| GET | `/api/categories/{id}` | ✅ | Get category by ID |
| PUT | `/api/categories/{id}` | ✅ | Update category |
| DELETE | `/api/categories/{id}` | ✅ | Delete category |

### Products
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/products` | ✅ | Create product |
| GET | `/api/products` | ✅ | Get all products |
| GET | `/api/products/{id}` | ✅ | Get product by ID |
| PUT | `/api/products/{id}` | ✅ | Update product |
| DELETE | `/api/products/{id}` | ✅ | Delete product |
| POST | `/api/products/search` | ✅ | Search products with filters |

### Cart
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/cart/{userId}` | ✅ | Add item to cart |
| GET | `/api/cart/{userId}` | ✅ | Get cart |
| PUT | `/api/cart/{userId}/{productId}?quantity=N` | ✅ | Update item quantity |
| DELETE | `/api/cart/{userId}/{productId}` | ✅ | Remove item |
| DELETE | `/api/cart/{userId}` | ✅ | Clear entire cart |

### Orders
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/orders/create` | ✅ | Place order from cart |
| GET | `/api/orders/{orderId}` | ✅ | Get order by ID |
| GET | `/api/orders/my` | ✅ | Get my orders |
| GET | `/api/orders/all` | ✅ | Get all orders (admin) |
| PUT | `/api/orders/{orderId}/status?status=SHIPPED` | ✅ | Update order status |

### Wishlist
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/wishlist` | ✅ | Add to wishlist |
| GET | `/api/wishlist` | ✅ | Get my wishlist |
| DELETE | `/api/wishlist/{productId}` | ✅ | Remove from wishlist |

### Reviews
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/reviews` | ✅ | Add review |
| GET | `/api/reviews/product/{productId}` | ✅ | Get reviews for a product |
| GET | `/api/reviews/my-reviews` | ✅ | Get my reviews |
| PUT | `/api/reviews/{reviewId}` | ✅ | Update my review |
| DELETE | `/api/reviews/{reviewId}` | ✅ | Delete my review |

### Payments
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| POST | `/api/payments` | ✅ | Process payment for order |
| GET | `/api/payments/order/{orderId}` | ✅ | Get payment by order |
| GET | `/api/payments` | ✅ | Get all payments (admin) |

### Notifications
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| GET | `/api/notifications` | ✅ | Get all my notifications |
| GET | `/api/notifications/unread` | ✅ | Get unread notifications |
| PATCH | `/api/notifications/{id}/read` | ✅ | Mark notification as read |
| PATCH | `/api/notifications/read-all` | ✅ | Mark all as read |

### Admin
| Method | URL | Auth | Description |
|--------|-----|:----:|-------------|
| GET | `/api/admin/dashboard` | ✅ | Get dashboard statistics |

---

## 11. Data Flow Diagrams

### Complete Purchase Flow
```
Client                                      API
  │  POST /api/auth/register                 │
  │─────────────────────────────────────────→│
  │  201 { id, name, email, role }           │
  │←─────────────────────────────────────────│
  │                                          │
  │  POST /api/auth/login                    │
  │─────────────────────────────────────────→│
  │  200 { token: "eyJ..." }                 │
  │←─────────────────────────────────────────│
  │                                          │
  │  GET /api/products [Authorization: Bearer]│
  │─────────────────────────────────────────→│
  │  200 [{ product list }]                  │
  │←─────────────────────────────────────────│
  │                                          │
  │  POST /api/cart/{userId}                 │
  │─────────────────────────────────────────→│
  │  200 { cart with items }                 │
  │←─────────────────────────────────────────│
  │                                          │
  │  POST /api/orders/create                 │
  │─────────────────────────────────────────→│
  │  200 { order, cart cleared }             │
  │←─────────────────────────────────────────│
  │                                          │
  │  POST /api/payments                      │
  │─────────────────────────────────────────→│
  │  201 { payment recorded }                │
  │←─────────────────────────────────────────│
```

### JWT Authentication Flow
```
Every Protected Request:
  Client: Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
       ↓
  JwtFilter.doFilterInternal()
       ↓
  jwtService.isTokenValid(token) → true
       ↓
  jwtService.extractEmail(token) → "user@example.com"
       ↓
  userDetailsService.loadUserByUsername("user@example.com")
       ↓
  SecurityContextHolder.setAuthentication(auth)
       ↓
  Controller method executes
       ↓
  getCurrentUser() → userRepository.findByEmail(authentication.getName())
```

---

## 12. Enums Reference

### `Role`
```
ROLE_USER     ← Regular customer
ROLE_ADMIN    ← Administrator
```

### `OrderStatus`
```
PENDING       ← Order placed, awaiting confirmation
CONFIRMED     ← Admin confirmed
PROCESSING    ← Being prepared
SHIPPED       ← Dispatched
DELIVERED     ← Received by customer
CANCELLED     ← Cancelled
```

### `PaymentStatus`
```
PENDING   ← Not yet paid
PAID      ← Payment received
FAILED    ← Payment failed
REFUNDED  ← Amount refunded
```

### `PaymentMethod`
```
COD    ← Cash On Delivery
UPI    ← UPI Transfer
CARD   ← Credit/Debit Card
```

### `NotificationType`
```
ORDER_PLACED
ORDER_CONFIRMED
ORDER_SHIPPED
ORDER_DELIVERED
```

### `CouponType` *(defined, not yet used)*
```
PERCENTAGE    ← e.g., 10% off
FIXED_AMOUNT  ← e.g., ₹100 off
```

---

## 13. DTOs Reference

### Request DTOs

| DTO | Fields |
|-----|--------|
| `LoginRequest` | email, password |
| `RegisterRequest` | name, email, password |
| `UserRequest` | name, email, password |
| `ProductRequest` | name, description, price, stock, imageUrl, categoryId |
| `ProductSearchRequest` | name, categoryId, minPrice, maxPrice, active |
| `CartRequest` | productId, quantity |
| `AddToCartRequest` | productId, quantity |
| `OrderRequest` | shippingAddress |
| `WishlistRequest` | productId |
| `ReviewRequest` | productId, rating, comment |
| `PaymentRequest` | orderId, paymentMethod, transactionId |

### Response DTOs

| DTO | Key Fields |
|-----|-----------|
| `LoginResponse` | token |
| `RegisterResponse` | id, name, email, role |
| `UserResponse` | id, name, email, role |
| `ProductResponse` | id, name, description, price, stock, imageUrl, active, categoryId, categoryName |
| `CartResponse` | cartId, userId, items, totalAmount, totalItems |
| `CartItemResponse` | productId, productName, imageUrl, price, quantity, totalPrice |
| `OrderResponse` | id, orderNumber, totalAmount, orderStatus, paymentStatus, shippingAddress, orderDate, items |
| `OrderItemResponse` | productId, productName, quantity, price, subtotal |
| `WishlistResponse` | wishlistId, productId, productName, price, imageUrl |
| `ReviewResponse` | id, userId, userName, productId, productName, rating, comment, createdAt |
| `PaymentResponse` | id, orderId, orderNumber, amount, paymentMethod, paymentStatus, transactionId, paymentDate |
| `NotificationResponse` | id, message, type, isRead, createdAt |
| `DashboardResponse` | totalUsers, totalProducts, totalOrders, totalCategories, totalRevenue, pendingOrders, deliveredOrders |
| `ApiResponse<T>` | success, message, data |

---

## 14. Setup & Running

### Prerequisites
- Java 21+
- Maven 3.x
- MySQL 8.x (running locally)

### Step 1: Configure Database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

### Step 2: Build
```bash
cd e-commers
mvn clean install -DskipTests
```

### Step 3: Run
```bash
mvn spring-boot:run
```
or:
```bash
java -jar target/auth-service-0.0.1-SNAPSHOT.jar
```

### Step 4: Access
| URL | Purpose |
|-----|---------|
| `http://localhost:8080/swagger-ui.html` | Interactive API documentation |
| `http://localhost:8080/api-docs` | Raw OpenAPI JSON |
| `http://localhost:8080/actuator/health` | Health check endpoint |

### Using Swagger UI with JWT Auth
1. POST `/api/auth/register` → create account
2. POST `/api/auth/login` → get token
3. Click **Authorize** button (top right, lock icon)
4. Enter: `Bearer <your_token_here>`
5. All protected endpoints are now unlocked

---

## 15. Known Limitations & Future Improvements

### Current Limitations

| Area | Issue |
|------|-------|
| Package naming | `pement` package should be named `payment` |
| Cart endpoints | Use `userId` path variable instead of SecurityContext (inconsistent with other modules) |
| Order controller | Does not wrap responses in `ApiResponse<>` (inconsistent) |
| Notifications | Not automatically triggered on order status changes |
| Role enforcement | No `@PreAuthorize` to restrict admin-only endpoints |
| Pagination | All list endpoints return full data (no `Pageable`) |
| Input validation | No `@Valid` / `@NotBlank` / `@Min` on request DTOs |
| Image upload | `imageUrl` is plain string — no real file upload |

### Suggested Improvements

1. **Role-based access control** — add `@PreAuthorize("hasRole('ADMIN')")` on admin endpoints
2. **Pagination** — use `Pageable` on product, order, and notification list endpoints
3. **Bean Validation** — add `@Valid` + `@NotBlank`, `@Min`, `@Max` to all request DTOs
4. **Auto-notifications** — trigger `NotificationService.sendNotification()` in `OrderServiceImpl` on status change
5. **Fix Cart controller** — use `SecurityContextHolder` instead of `userId` path variable
6. **Coupon / Discount system** — implement using the already-defined `CouponType` enum
7. **Image upload** — integrate AWS S3 or local file storage
8. **Email notifications** — add Spring Mail for order confirmation emails
9. **Refresh token** — implement refresh token for seamless re-authentication
10. **Rate limiting** — protect auth endpoints against brute force
11. **Fix package typo** — rename `pement` → `payment`
12. **Stock management** — decrement product stock when order is placed

---

*Documentation for E-Commerce Spring Boot REST API — Satish · September 2026*
