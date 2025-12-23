# API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication

All endpoints (except `/api/auth/**`) require JWT authentication.

### Getting a JWT Token

**Endpoint**: `POST /api/auth/login`

**Request Body**:
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response** (200 OK):
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "role": "CLIENT",
  "fullName": "John Doe",
  "email": "user@example.com",
  "userId": 1,
  "loginAt": "2025-12-05T22:36:50"
}
```

**Using the Token**:
Include in request headers:
```
Authorization: Bearer <your-token-here>
```

---

## Authentication Endpoints

### POST /api/auth/login
Authenticates a user and returns a JWT token.

**Request**:
- Content-Type: `application/json`
- Body: `{ "email": string, "password": string }`

**Response**:
- 200 OK: Returns token and user information
- 401 Unauthorized: Invalid credentials
- 400 Bad Request: Validation errors

---

## User Management Endpoints

### GET /api/users
Get all users.

**Authentication**: Required

**Response** (200 OK):
```json
[
  {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "role": "CLIENT",
    "active": true,
    "createdAt": "2025-12-05T10:00:00"
  }
]
```

### GET /api/users/{id}
Get user by ID.

**Parameters**:
- `id` (path, required): User ID

**Authentication**: Required

**Response** (200 OK): User object

### GET /api/users/by-email
Get user by email.

**Parameters**:
- `email` (query, required): User email

**Authentication**: Required

### POST /api/users
Create new user.

**Parameters**:
- `userId` (query, required): ID of current user performing the action

**Authentication**: Required

**Request Body**:
```json
{
  "email": "newuser@example.com",
  "password": "password123",
  "fullName": "New User",
  "role": "CLIENT",
  "active": true
}
```

### PUT /api/users/{id}
Update existing user.

**Parameters**:
- `id` (path, required): User ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### DELETE /api/users/{id}
Delete user.

**Parameters**:
- `id` (path, required): User ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Product Management Endpoints

### GET /api/products
Get all products.

**Authentication**: Required

**Response** (200 OK): Array of Product objects

### GET /api/products/active
Get all active products only.

**Authentication**: Required

### GET /api/products/{id}
Get product by ID.

**Parameters**:
- `id` (path, required): Product ID

**Authentication**: Required

### GET /api/products/supplier/{supplierId}
Get products by supplier ID.

**Parameters**:
- `supplierId` (path, required): Supplier ID

**Authentication**: Required

### GET /api/products/active/supplier/{supplierId}
Get active products by supplier ID.

**Parameters**:
- `supplierId` (path, required): Supplier ID

**Authentication**: Required

### POST /api/products
Create new product.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "name": "Tomatoes",
  "description": "Fresh red tomatoes",
  "unit": "kg",
  "price": 5.99,
  "stockQuantity": 100,
  "isActive": true
}
```

### PUT /api/products/{id}
Update existing product.

**Parameters**:
- `id` (path, required): Product ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### PATCH /api/products/{id}/stock
Update product stock quantity only.

**Parameters**:
- `id` (path, required): Product ID
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "stockQuantity": 150
}
```

### PATCH /api/products/{id}/price
Update product price only.

**Parameters**:
- `id` (path, required): Product ID
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "price": 6.99
}
```

### DELETE /api/products/{id}
Delete product.

**Parameters**:
- `id` (path, required): Product ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Client Management Endpoints

### GET /api/clients
Get all clients.

**Authentication**: Required

### GET /api/clients/{id}
Get client by ID.

**Parameters**:
- `id` (path, required): Client ID

**Authentication**: Required

### GET /api/clients/by-email
Get client by email.

**Parameters**:
- `email` (query, required): Client email

**Authentication**: Required

### POST /api/clients
Create new client.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "email": "client@example.com",
  "name": "Client Name",
  "phone": "123-456-7890"
}
```

### PUT /api/clients/{id}
Update existing client.

**Parameters**:
- `id` (path, required): Client ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### PATCH /api/clients/{id}/contact
Update client contact information only.

**Parameters**:
- `id` (path, required): Client ID
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "email": "newemail@example.com",
  "phone": "987-654-3210"
}
```

### DELETE /api/clients/{id}
Delete client.

**Parameters**:
- `id` (path, required): Client ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### GET /api/clients/supplier/{supplierUserId}
Get clients who have ordered from a specific supplier.

**Parameters**:
- `supplierUserId` (path, required): Supplier user ID

**Authentication**: Required

---

## Supplier Management Endpoints

### GET /api/suppliers
Get all active suppliers.

**Authentication**: Required

### GET /api/suppliers/{id}
Get supplier by ID.

**Parameters**:
- `id` (path, required): Supplier ID

**Authentication**: Required

### GET /api/suppliers/by-user/{userId}
Get supplier by user ID.

**Parameters**:
- `userId` (path, required): User ID

**Authentication**: Required

### POST /api/suppliers
Create or update supplier.

**Parameters**:
- `userId` (query, required): User ID

**Authentication**: Required

**Request Body**:
```json
{
  "name": "Supplier Name",
  "email": "supplier@example.com",
  "phone": "123-456-7890",
  "address": "123 Main St",
  "active": true
}
```

### DELETE /api/suppliers/{id}
Delete supplier.

**Parameters**:
- `id` (path, required): Supplier ID
- `userid` (query, required): Current user ID

**Authentication**: Required

---

## Quotation Management Endpoints

### GET /api/quotations
Get all quotations.

**Authentication**: Required

### GET /api/quotations/{id}
Get quotation by ID.

**Parameters**:
- `id` (path, required): Quotation ID

**Authentication**: Required

### GET /api/quotations/client/{clientId}
Get quotations for specific client.

**Parameters**:
- `clientId` (path, required): Client ID

**Authentication**: Required

### GET /api/quotations/supplier/{supplierUserId}
Get quotations created by specific supplier.

**Parameters**:
- `supplierUserId` (path, required): Supplier user ID

**Authentication**: Required

### GET /api/quotations/available
Get available (non-draft) quotations for clients to view.

**Authentication**: Required

### GET /api/quotations/available/supplier/{supplierUserId}
Get available quotations by specific supplier user ID.

**Parameters**:
- `supplierUserId` (path, required): Supplier user ID

**Authentication**: Required

### GET /api/quotations/available/by-supplier/{supplierId}
Get available quotations by supplier ID.

**Parameters**:
- `supplierId` (path, required): Supplier ID

**Authentication**: Required

### POST /api/quotations
Create new quotation.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "quoteNumber": "Q-2025-001",
  "client": { "id": 1 },
  "status": "DRAFT",
  "validUntil": "2025-12-31",
  "subtotal": 1000.00,
  "items": []
}
```

### PUT /api/quotations/{id}
Update existing quotation.

**Parameters**:
- `id` (path, required): Quotation ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### PATCH /api/quotations/{id}/status
Update quotation status only.

**Parameters**:
- `id` (path, required): Quotation ID
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "status": "SENT"
}
```

### DELETE /api/quotations/{id}
Delete quotation.

**Parameters**:
- `id` (path, required): Quotation ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Quotation Item Endpoints

### GET /api/quotation-items
Get all quotation items.

**Authentication**: Required

### GET /api/quotation-items/quotation/{quotationId}
Get all items for a quotation.

**Parameters**:
- `quotationId` (path, required): Quotation ID

**Authentication**: Required

### POST /api/quotation-items
Create new quotation item.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

### PUT /api/quotation-items/{id}
Update existing quotation item.

**Parameters**:
- `id` (path, required): Item ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### DELETE /api/quotation-items/{id}
Delete quotation item.

**Parameters**:
- `id` (path, required): Item ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Order Management Endpoints

### GET /api/orders
Get all orders.

**Authentication**: Required

### GET /api/orders/{id}
Get order by ID.

**Parameters**:
- `id` (path, required): Order ID

**Authentication**: Required

### GET /api/orders/client/{clientId}
Get orders for specific client.

**Parameters**:
- `clientId` (path, required): Client ID

**Authentication**: Required

### GET /api/orders/supplier/{supplierUserId}
Get orders for specific supplier.

**Parameters**:
- `supplierUserId` (path, required): Supplier user ID

**Authentication**: Required

### GET /api/orders/quotation/{quotationId}
Get orders for a specific quotation.

**Parameters**:
- `quotationId` (path, required): Quotation ID

**Authentication**: Required

### POST /api/orders
Create new order.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

### POST /api/orders/from-quotation/{quotationId}
Create order from quotation.

**Parameters**:
- `quotationId` (path, required): Quotation ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### PUT /api/orders/{id}
Update existing order.

**Parameters**:
- `id` (path, required): Order ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### PATCH /api/orders/{id}/status
Update order status only.

**Parameters**:
- `id` (path, required): Order ID
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "status": "ACCEPTED"
}
```

### DELETE /api/orders/{id}
Delete order.

**Parameters**:
- `id` (path, required): Order ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Order Item Endpoints

### GET /api/order-items/order/{orderId}
Get all items for an order.

**Parameters**:
- `orderId` (path, required): Order ID

**Authentication**: Required

### POST /api/order-items
Create new order item.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

### PUT /api/order-items/{id}
Update existing order item.

**Parameters**:
- `id` (path, required): Item ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### DELETE /api/order-items/{id}
Delete order item.

**Parameters**:
- `id` (path, required): Item ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Invoice Management Endpoints

### GET /api/invoices
Get all invoices.

**Authentication**: Required

### GET /api/invoices/{id}
Get invoice by ID.

**Parameters**:
- `id` (path, required): Invoice ID

**Authentication**: Required

### GET /api/invoices/client/{clientId}
Get invoices for specific client.

**Parameters**:
- `clientId` (path, required): Client ID

**Authentication**: Required

### GET /api/invoices/supplier/{supplierUserId}
Get invoices for specific supplier.

**Parameters**:
- `supplierUserId` (path, required): Supplier user ID

**Authentication**: Required

### POST /api/invoices
Create new invoice.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

### PUT /api/invoices/{id}
Update existing invoice.

**Parameters**:
- `id` (path, required): Invoice ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### PATCH /api/invoices/{id}/status
Update invoice status only.

**Parameters**:
- `id` (path, required): Invoice ID
- `userId` (query, required): ID of current user

**Authentication**: Required

**Request Body**:
```json
{
  "status": "PAID"
}
```

### DELETE /api/invoices/{id}
Delete invoice.

**Parameters**:
- `id` (path, required): Invoice ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Invoice Item Endpoints

### GET /api/invoice-items/invoice/{invoiceId}
Get all items for an invoice.

**Parameters**:
- `invoiceId` (path, required): Invoice ID

**Authentication**: Required

### GET /api/invoice-items/revenue-stats
Get product revenue statistics for 3D visualization (supplier-specific).

**Parameters**:
- `supplierUserId` (query, required): Supplier user ID

**Authentication**: Required

### POST /api/invoice-items
Create new invoice item.

**Parameters**:
- `userId` (query, required): ID of current user

**Authentication**: Required

### PUT /api/invoice-items/{id}
Update existing invoice item.

**Parameters**:
- `id` (path, required): Item ID
- `userId` (query, required): ID of current user

**Authentication**: Required

### DELETE /api/invoice-items/{id}
Delete invoice item.

**Parameters**:
- `id` (path, required): Item ID
- `userId` (query, required): ID of current user

**Authentication**: Required

---

## Quote Acceptance Endpoints

### POST /api/quote-acceptance/accept
Accept a quotation.

**Parameters**:
- `quotationId` (query, required): Quotation ID
- `userId` (query, optional): Current user ID

**Authentication**: Required

**Request Body**:
```json
{
  "signedBy": "John Doe",
  "token": "optional-token"
}
```

### POST /api/quote-acceptance/reject
Reject a quotation.

**Parameters**:
- `quotationId` (query, required): Quotation ID
- `userId` (query, optional): Current user ID

**Authentication**: Required

**Request Body**:
```json
{
  "reason": "Price too high"
}
```

### GET /api/quote-acceptance/by-quotation/{quotationId}
Get acceptance for a quotation.

**Parameters**:
- `quotationId` (path, required): Quotation ID

**Authentication**: Required

### GET /api/quote-acceptance/by-token/{token}
Get acceptance by token.

**Parameters**:
- `token` (path, required): Acceptance token

**Authentication**: Required

### GET /api/quote-acceptance/accept
Accept quotation (GET endpoint).

**Parameters**:
- `quotationId` (query, required): Quotation ID
- `userId` (query, required): User ID
- `signedBy` (query, optional): Signer name

**Authentication**: Required

---

## Audit Log Endpoints

### GET /api/audit
Get all audit logs filtered by current user's permissions.

**Parameters**:
- `userId` (query, required): Current user ID

**Authentication**: Required

### GET /api/audit/entity
Get audit logs for a specific entity.

**Parameters**:
- `entityName` (query, required): Entity name (e.g., "User", "Product")
- `entityId` (query, required): Entity ID

**Authentication**: Required

### GET /api/audit/user/{userId}
Get audit logs for a specific user.

**Parameters**:
- `userId` (path, required): User ID

**Authentication**: Required

---

## Error Responses

### 400 Bad Request
Validation errors or invalid input.

**Example**:
```json
{
  "timestamp": "2025-12-05T22:24:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Input validation failed",
  "fieldErrors": {
    "email": "Email must be valid",
    "password": "Password is required"
  }
}
```

### 401 Unauthorized
Missing or invalid authentication token.

**Example**:
```json
{
  "error": "Invalid email or password"
}
```

### 403 Forbidden
User doesn't have permission to access the resource.

### 404 Not Found
Resource not found.

### 500 Internal Server Error
Server error.

**Example**:
```json
{
  "timestamp": "2025-12-05T22:24:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

---

## Common Status Codes

- **200 OK**: Request successful
- **201 Created**: Resource created successfully
- **204 No Content**: Request successful, no content to return
- **400 Bad Request**: Invalid request
- **401 Unauthorized**: Authentication required
- **403 Forbidden**: Access denied
- **404 Not Found**: Resource not found
- **500 Internal Server Error**: Server error

---

**Note**: All endpoints require JWT authentication except `/api/auth/login`. Include the token in the `Authorization` header as: `Bearer <your-token>`

