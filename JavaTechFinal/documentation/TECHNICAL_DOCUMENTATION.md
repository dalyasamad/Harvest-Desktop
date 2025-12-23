# Technical Documentation

## Overview

This document provides comprehensive technical documentation for all methods, classes, and components in the JavaTechFinal application. Each method includes parameter descriptions, return types, and functionality details.

---

## Table of Contents

1. [Authentication Module](#authentication-module)
2. [User Management Module](#user-management-module)
3. [Product Management Module](#product-management-module)
4. [Client Management Module](#client-management-module)
5. [Supplier Management Module](#supplier-management-module)
6. [Quotation Management Module](#quotation-management-module)
7. [Order Management Module](#order-management-module)
8. [Invoice Management Module](#invoice-management-module)
9. [Audit Logging Module](#audit-logging-module)
10. [Configuration Classes](#configuration-classes)
11. [Exception Handling](#exception-handling)

---

## Authentication Module

### AuthController

#### `login(LoginRequest req)`
Authenticates a user and returns a JWT token.

**Parameters**:
- `req` (LoginRequest): Login request object containing:
  - `email` (String, required): User email address
  - `password` (String, required): User password

**Returns**: `ResponseEntity<?>`
- Success (200): Map containing:
  - `token` (String): JWT authentication token
  - `role` (String): User role (CLIENT/SUPPLIER)
  - `fullName` (String): User's full name
  - `email` (String): User's email
  - `userId` (Long): User ID
  - `loginAt` (String): Login timestamp
- Error (401): Map with `error` key containing error message
- Error (400): Validation error details

**Behavior**:
- Validates email format and password presence
- Checks user exists and account is active
- Supports both hashed (BCrypt) and plain text passwords
- Automatically upgrades plain text passwords to hashed format
- Generates JWT token with user details

---

## User Management Module

### UserController

#### `getAllUsers()`
Retrieves all users in the system.

**Parameters**: None

**Returns**: `ResponseEntity<List<User>>`
- Success (200): List of all User objects

**Authentication**: Required (JWT)

---

#### `getUserById(Long id)`
Retrieves a user by their ID.

**Parameters**:
- `id` (Long, path, required, positive): User ID

**Returns**: `ResponseEntity<User>`
- Success (200): User object
- Error: If user not found

**Authentication**: Required (JWT)

---

#### `getUserByEmail(String email)`
Retrieves a user by their email address.

**Parameters**:
- `email` (String, query, required, valid email format): User email

**Returns**: `ResponseEntity<User>`
- Success (200): User object
- Error: If user not found

**Authentication**: Required (JWT)

---

#### `createUser(Long currentUserId, User user)`
Creates a new user account.

**Parameters**:
- `currentUserId` (Long, query, required, positive): ID of user performing the action
- `user` (User, body, required, validated): User object to create

**Returns**: `ResponseEntity<User>`
- Success (200): Created User object with generated ID

**Authentication**: Required (JWT)

**Validation**: Email format, password requirements

---

#### `updateUser(Long id, Long currentUserId, User user)`
Updates an existing user account.

**Parameters**:
- `id` (Long, path, required, positive): User ID to update
- `currentUserId` (Long, query, required, positive): ID of user performing the action
- `user` (User, body, required, validated): Updated User object

**Returns**: `ResponseEntity<User>`
- Success (200): Updated User object

**Authentication**: Required (JWT)

---

#### `deleteUser(Long id, Long currentUserId)`
Deletes a user account.

**Parameters**:
- `id` (Long, path, required, positive): User ID to delete
- `currentUserId` (Long, query, required, positive): ID of user performing the action

**Returns**: `ResponseEntity<Void>`
- Success (204): No content

**Authentication**: Required (JWT)

---

### UserService

#### `getAllUsers()`
Retrieves all users from the database.

**Parameters**: None

**Returns**: `List<User>`
- List of all User entities

**Transaction**: Read-only

---

#### `getUserById(Long id)`
Retrieves a user by ID.

**Parameters**:
- `id` (Long): User ID

**Returns**: `User`
- User entity
- Throws `RuntimeException` if user not found

**Transaction**: Read-only

---

#### `getUserByEmail(String email)`
Retrieves a user by email address.

**Parameters**:
- `email` (String): User email address

**Returns**: `User`
- User entity
- Throws `RuntimeException` if email not found

---

#### `saveUser(Long currentUserId, User user)`
Saves or updates a user. Handles password encoding automatically.

**Parameters**:
- `currentUserId` (Long): ID of user performing the action (for audit logging)
- `user` (User): User entity to save/update

**Returns**: `User`
- Saved User entity with generated/updated ID

**Behavior**:
- Detects if this is a create or update operation
- Automatically encodes passwords using BCrypt
- Preserves existing password if not provided during update
- Creates audit log entry

**Transaction**: Required

---

#### `deleteUser(Long currentUserId, Long userId)`
Deletes a user from the system.

**Parameters**:
- `currentUserId` (Long): ID of user performing the deletion
- `userId` (Long): ID of user to delete

**Returns**: `void`

**Behavior**:
- Creates audit log entry before deletion
- Throws exception if user not found

**Transaction**: Required

---

#### `getActiveUsers()`
Retrieves all active users only.

**Parameters**: None

**Returns**: `List<User>`
- List of users where `active = true`

**Transaction**: Required

---

#### `deactivateUser(Long currentUserId, Long userId)`
Soft deletes a user by setting active status to false.

**Parameters**:
- `currentUserId` (Long): ID of user performing the action
- `userId` (Long): ID of user to deactivate

**Returns**: `void`

**Behavior**:
- Sets user's active flag to false
- Creates audit log entry

**Transaction**: Required

---

## Product Management Module

### ProductController

#### `getAllProducts()`
Retrieves all products in the system.

**Parameters**: None

**Returns**: `ResponseEntity<List<Product>>`
- Success (200): List of all Product objects

**Authentication**: Required (JWT)

---

#### `getActiveProducts()`
Retrieves only active products.

**Parameters**: None

**Returns**: `ResponseEntity<List<Product>>`
- Success (200): List of active Product objects (where `isActive = true`)

**Authentication**: Required (JWT)

---

#### `getProductsBySupplier(Long supplierId)`
Retrieves all products for a specific supplier.

**Parameters**:
- `supplierId` (Long, path, required, positive): Supplier ID

**Returns**: `ResponseEntity<List<Product>>`
- Success (200): List of Product objects for the supplier

**Authentication**: Required (JWT)

---

#### `getActiveProductsBySupplier(Long supplierId)`
Retrieves active products for a specific supplier.

**Parameters**:
- `supplierId` (Long, path, required, positive): Supplier ID

**Returns**: `ResponseEntity<List<Product>>`
- Success (200): List of active Product objects for the supplier

**Authentication**: Required (JWT)

---

#### `getProductById(Long id)`
Retrieves a product by ID.

**Parameters**:
- `id` (Long, path, required, positive): Product ID

**Returns**: `ResponseEntity<Product>`
- Success (200): Product object

**Authentication**: Required (JWT)

---

#### `createProduct(Long currentUserId, Product product)`
Creates a new product.

**Parameters**:
- `currentUserId` (Long, query, required, positive): ID of user performing the action
- `product` (Product, body, required, validated): Product object to create

**Returns**: `ResponseEntity<Product>`
- Success (200): Created Product object

**Authentication**: Required (JWT)

**Validation**: Name, unit, price required; price must be non-negative

---

#### `updateProduct(Long id, Long currentUserId, Product product)`
Updates an existing product.

**Parameters**:
- `id` (Long, path, required, positive): Product ID to update
- `currentUserId` (Long, query, required, positive): ID of user performing the action
- `product` (Product, body, required, validated): Updated Product object

**Returns**: `ResponseEntity<Product>`
- Success (200): Updated Product object

**Authentication**: Required (JWT)

---

#### `updateStock(Long id, Long currentUserId, StockUpdateRequest req)`
Updates only the stock quantity of a product.

**Parameters**:
- `id` (Long, path, required, positive): Product ID
- `currentUserId` (Long, query, required, positive): ID of user performing the action
- `req` (StockUpdateRequest, body, required, validated): Request containing:
  - `stockQuantity` (Integer, required, min: 0): New stock quantity

**Returns**: `ResponseEntity<Product>`
- Success (200): Updated Product object

**Authentication**: Required (JWT)

---

#### `updatePrice(Long id, Long currentUserId, PriceUpdateRequest req)`
Updates only the price of a product.

**Parameters**:
- `id` (Long, path, required, positive): Product ID
- `currentUserId` (Long, query, required, positive): ID of user performing the action
- `req` (PriceUpdateRequest, body, required, validated): Request containing:
  - `price` (BigDecimal, required, min: 0): New price

**Returns**: `ResponseEntity<Product>`
- Success (200): Updated Product object

**Authentication**: Required (JWT)

---

#### `deleteProduct(Long id, Long currentUserId)`
Deletes a product.

**Parameters**:
- `id` (Long, path, required, positive): Product ID to delete
- `currentUserId` (Long, query, required, positive): ID of user performing the action

**Returns**: `ResponseEntity<Void>`
- Success (204): No content

**Authentication**: Required (JWT)

---

## Configuration Classes

### JwtTokenProvider

#### `generateToken(UserDetails userDetails)`
Generates a JWT token from UserDetails object.

**Parameters**:
- `userDetails` (UserDetails): Spring Security UserDetails object

**Returns**: `String`
- JWT token string

---

#### `generateToken(String username, String role, Long userId)`
Generates a JWT token with custom claims.

**Parameters**:
- `username` (String): User email/username
- `role` (String): User role
- `userId` (Long): User ID

**Returns**: `String`
- JWT token string with claims: role, userId, subject

---

#### `getUsernameFromToken(String token)`
Extracts username from JWT token.

**Parameters**:
- `token` (String): JWT token

**Returns**: `String`
- Username (email) from token

**Throws**: JwtException if token is invalid

---

#### `getRoleFromToken(String token)`
Extracts role from JWT token.

**Parameters**:
- `token` (String): JWT token

**Returns**: `String`
- User role from token

---

#### `getUserIdFromToken(String token)`
Extracts user ID from JWT token.

**Parameters**:
- `token` (String): JWT token

**Returns**: `Long`
- User ID from token

---

#### `validateToken(String token, UserDetails userDetails)`
Validates token against UserDetails.

**Parameters**:
- `token` (String): JWT token to validate
- `userDetails` (UserDetails): UserDetails to validate against

**Returns**: `Boolean`
- `true` if token is valid and matches user, `false` otherwise

---

#### `validateToken(String token)`
Validates token format and expiration.

**Parameters**:
- `token` (String): JWT token to validate

**Returns**: `Boolean`
- `true` if token is valid and not expired, `false` otherwise

---

### SecurityConfig

#### `securityFilterChain(HttpSecurity http)`
Configures Spring Security filter chain with JWT authentication.

**Parameters**:
- `http` (HttpSecurity): Spring Security HttpSecurity builder

**Returns**: `SecurityFilterChain`
- Configured security filter chain

**Behavior**:
- Disables CSRF protection
- Sets stateless session management
- Allows `/api/auth/**` endpoints without authentication
- Requires authentication for all other endpoints
- Adds JWT authentication filter

---

#### `passwordEncoder()`
Creates BCrypt password encoder bean.

**Returns**: `PasswordEncoder`
- BCrypt password encoder instance

---

#### `authenticationProvider()`
Creates authentication provider for username/password authentication.

**Returns**: `DaoAuthenticationProvider`
- Configured authentication provider with UserDetailsService and PasswordEncoder

---

#### `authenticationManager(AuthenticationConfiguration authConfig)`
Creates authentication manager.

**Parameters**:
- `authConfig` (AuthenticationConfiguration): Authentication configuration

**Returns**: `AuthenticationManager`
- Authentication manager instance

**Throws**: Exception if configuration fails

---

### GlobalExceptionHandler

#### `handleValidationExceptions(MethodArgumentNotValidException ex)`
Handles validation errors from `@Valid` annotations.

**Parameters**:
- `ex` (MethodArgumentNotValidException): Validation exception

**Returns**: `ResponseEntity<Map<String, Object>>`
- Error response (400) containing:
  - `timestamp`: Error timestamp
  - `status`: HTTP status code (400)
  - `error`: Error type
  - `message`: Error message
  - `fieldErrors`: Map of field names to error messages

---

#### `handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request)`
Handles illegal argument exceptions.

**Parameters**:
- `ex` (IllegalArgumentException): Exception object
- `request` (WebRequest): Web request object

**Returns**: `ResponseEntity<Map<String, Object>>`
- Error response (400) with exception details

---

#### `handleRuntimeException(RuntimeException ex, WebRequest request)`
Handles runtime exceptions.

**Parameters**:
- `ex` (RuntimeException): Exception object
- `request` (WebRequest): Web request object

**Returns**: `ResponseEntity<Map<String, Object>>`
- Error response (500) with exception details

---

#### `handleAuthenticationException(AuthenticationException ex, WebRequest request)`
Handles authentication failures.

**Parameters**:
- `ex` (AuthenticationException): Exception object
- `request` (WebRequest): Web request object

**Returns**: `ResponseEntity<Map<String, Object>>`
- Error response (401) with authentication error details

---

#### `handleAccessDeniedException(AccessDeniedException ex, WebRequest request)`
Handles access denied errors.

**Parameters**:
- `ex` (AccessDeniedException): Exception object
- `request` (WebRequest): Web request object

**Returns**: `ResponseEntity<Map<String, Object>>`
- Error response (403) with access denied message

---

#### `handleGenericException(Exception ex, WebRequest request)`
Catches all unhandled exceptions.

**Parameters**:
- `ex` (Exception): Exception object
- `request` (WebRequest): Web request object

**Returns**: `ResponseEntity<Map<String, Object>>`
- Error response (500) with generic error message

---

## Note

This is a comprehensive overview. For complete method documentation including all Controllers, Services, Repositories, and utility classes, refer to the Java source files which contain inline JavaDoc comments.

---

**Last Updated**: December 2025

