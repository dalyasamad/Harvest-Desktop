# Database Schema Documentation

## Overview

The JavaTechFinal application uses PostgreSQL as the database management system. The schema consists of 12 main tables that support a supply chain management system for produce suppliers managing business with restaurants and supermarkets.

## Database Information

- **Database Name**: `harvest_jt`
- **Database Type**: PostgreSQL
- **ORM Framework**: Hibernate (JPA)
- **Schema Generation**: Automatic via Hibernate (`ddl-auto: update`)

## Entity Relationship Diagram (ERD)

```
┌──────────────┐         ┌──────────────┐
│    users     │◄───1:1──┤  suppliers   │
└──────┬───────┘         └──────┬───────┘
       │                        │
       │                        │
       │ 1:N                    │ 1:N
       │                        │
┌──────▼───────┐         ┌──────▼───────┐
│   clients    │         │   products   │
└──────┬───────┘         └──────┬───────┘
       │                        │
       │                        │
       │ 1:N                    │ 1:N
       │                        │
┌──────▼──────────────┐   ┌────▼──────┐
│   quotations        │   │quotation_ │
└──────┬──────────────┘   │  items    │
       │                  └───────────┘
       │ 1:1
       │
┌──────▼──────────────┐
│quote_acceptance     │
└─────────────────────┘

┌──────────────┐         ┌──────────────┐
│   clients    │         │  quotations  │
└──────┬───────┘         └──────┬───────┘
       │                        │
       │ 1:N                    │ 1:N
       │                        │
┌──────▼───────┐         ┌──────▼───────┐
│    orders    │         │ order_items  │
└──────┬───────┘         └──────────────┘
       │
       │ 1:N
       │
┌──────▼───────┐         ┌──────────────┐
│   invoices   │         │invoice_items │
└──────┬───────┘         └──────────────┘

┌──────────────┐
│  audit_log   │
└──────┬───────┘
       │
       │ N:1
       │
┌──────▼───────┐
│    users     │
└──────────────┘
```

## Tables

### 1. users

Stores user account information for both suppliers and clients.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated user ID         |
| email           | VARCHAR                | UNIQUE, NOT NULL     | User email address             |
| password        | VARCHAR                | NOT NULL             | Hashed password (BCrypt)       |
| full_name       | VARCHAR                |                      | User's full name               |
| role            | VARCHAR                | NOT NULL             | User role: SUPPLIER or CLIENT  |
| active          | BOOLEAN                | NOT NULL, DEFAULT true| Account active status         |
| created_at      | TIMESTAMP              | DEFAULT NOW()        | Account creation timestamp     |

**Indexes**:
- Primary Key: `id`
- Unique Index: `email`

**Relationships**:
- One-to-One with `suppliers` (via `user_id`)

---

### 2. suppliers

Stores supplier business information.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated supplier ID     |
| name            | VARCHAR                | NOT NULL             | Supplier business name         |
| email           | VARCHAR                |                      | Supplier contact email         |
| phone           | VARCHAR                |                      | Supplier contact phone         |
| address         | VARCHAR                |                      | Supplier business address      |
| active          | BOOLEAN                | DEFAULT true         | Supplier active status         |
| user_id         | BIGINT                 | UNIQUE, FOREIGN KEY  | Reference to users.id          |
| created_by      | BIGINT                 |                      | User ID who created record     |
| created_at      | TIMESTAMP              |                      | Record creation timestamp      |
| updated_by      | BIGINT                 |                      | User ID who last updated       |
| updated_at      | TIMESTAMP              |                      | Last update timestamp          |

**Indexes**:
- Primary Key: `id`
- Foreign Key: `user_id` → `users.id`

**Relationships**:
- One-to-One with `users`
- One-to-Many with `products`

---

### 3. clients

Stores client (restaurant/supermarket) information.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated client ID       |
| email           | VARCHAR                | UNIQUE, NOT NULL     | Client email address           |
| name            | VARCHAR                |                      | Client business name           |
| phone           | VARCHAR                |                      | Client contact phone           |
| created_at      | TIMESTAMP              | DEFAULT NOW()        | Record creation timestamp      |

**Indexes**:
- Primary Key: `id`
- Unique Index: `email`

**Relationships**:
- One-to-Many with `quotations`
- One-to-Many with `orders`
- One-to-Many with `invoices`

---

### 4. products

Stores product catalog information.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated product ID      |
| name            | VARCHAR                | NOT NULL             | Product name                   |
| description     | VARCHAR                |                      | Product description            |
| unit            | VARCHAR                | NOT NULL             | Unit of measurement (kg, lb, etc)|
| price           | DECIMAL(19,2)          | NOT NULL             | Product unit price             |
| stock_quantity  | INTEGER                | NOT NULL             | Available stock quantity       |
| is_active       | BOOLEAN                |                      | Product active status          |
| supplier_id     | BIGINT                 | FOREIGN KEY          | Reference to suppliers.id      |
| created_at      | TIMESTAMP              | DEFAULT NOW()        | Record creation timestamp      |

**Indexes**:
- Primary Key: `id`
- Foreign Key: `supplier_id` → `suppliers.id`

**Relationships**:
- Many-to-One with `suppliers`
- One-to-Many with `quotation_items`
- One-to-Many with `order_items`
- One-to-Many with `invoice_items`

---

### 5. quotations

Stores quotation/pricing information sent to clients.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated quotation ID    |
| quote_number    | VARCHAR                | UNIQUE               | Unique quotation number        |
| client_id       | BIGINT                 | FOREIGN KEY          | Reference to clients.id        |
| status          | VARCHAR                | DEFAULT 'DRAFT'      | Quotation status (enum)        |
| valid_until     | DATE                   |                      | Quotation validity date        |
| subtotal        | DECIMAL(19,2)          | DEFAULT 0            | Total quotation amount         |
| created_by      | BIGINT                 |                      | User ID who created quotation  |
| created_at      | TIMESTAMP              | DEFAULT NOW()        | Record creation timestamp      |

**Indexes**:
- Primary Key: `id`
- Unique Index: `quote_number`
- Foreign Key: `client_id` → `clients.id`

**Relationships**:
- Many-to-One with `clients`
- One-to-Many with `quotation_items`
- One-to-One with `quote_acceptance`
- One-to-Many with `orders`
- One-to-Many with `invoices`

**Status Values** (QuotationStatus enum):
- `DRAFT` - Initial draft state
- `SENT` - Sent to client
- `ACCEPTED` - Accepted by client
- `REJECTED` - Rejected by client
- `EXPIRED` - Past validity date

---

### 6. quotation_items

Stores individual line items within a quotation.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated item ID         |
| quotation_id    | BIGINT                 | FOREIGN KEY, NOT NULL| Reference to quotations.id     |
| product_id      | BIGINT                 | FOREIGN KEY          | Reference to products.id       |
| qty             | INTEGER                | NOT NULL             | Quantity                        |
| unit_price      | DECIMAL(19,2)          | NOT NULL             | Price per unit                  |
| line_total      | DECIMAL(19,2)          | NOT NULL             | Total line amount (qty × price)|

**Indexes**:
- Primary Key: `id`
- Foreign Keys: `quotation_id` → `quotations.id`, `product_id` → `products.id`

**Relationships**:
- Many-to-One with `quotations`
- Many-to-One with `products`

---

### 7. quote_acceptance

Stores quotation acceptance/rejection information.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated acceptance ID   |
| quotation_id    | BIGINT                 | FOREIGN KEY, UNIQUE  | Reference to quotations.id     |
| token           | VARCHAR                |                      | Unique acceptance token        |
| accepted        | BOOLEAN                |                      | Acceptance status (true/false) |
| signed_at       | TIMESTAMP              |                      | Acceptance timestamp           |
| signed_by       | VARCHAR                |                      | Name of person who signed      |

**Indexes**:
- Primary Key: `id`
- Foreign Key: `quotation_id` → `quotations.id` (One-to-One)

**Relationships**:
- One-to-One with `quotations`

---

### 8. orders

Stores client order information.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated order ID        |
| client_id       | BIGINT                 | FOREIGN KEY          | Reference to clients.id        |
| quotation_id    | BIGINT                 | FOREIGN KEY          | Reference to quotations.id     |
| status          | VARCHAR                | DEFAULT 'PENDING'    | Order status (enum)            |
| subtotal        | DECIMAL(19,2)          | DEFAULT 0            | Total order amount             |
| created_at      | TIMESTAMP              | DEFAULT NOW()        | Order creation timestamp       |

**Indexes**:
- Primary Key: `id`
- Foreign Keys: `client_id` → `clients.id`, `quotation_id` → `quotations.id`

**Relationships**:
- Many-to-One with `clients`
- Many-to-One with `quotations`
- One-to-Many with `order_items`
- One-to-Many with `invoices`

**Status Values** (OrderStatus enum):
- `PENDING` - Order placed, awaiting processing
- `ACCEPTED` - Order accepted by supplier
- `REJECTED` - Order rejected by supplier
- `FULFILLED` - Order completed and shipped
- `CANCELLED` - Order cancelled

---

### 9. order_items

Stores individual line items within an order.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated item ID         |
| order_id        | BIGINT                 | FOREIGN KEY          | Reference to orders.id         |
| product_id      | BIGINT                 | FOREIGN KEY          | Reference to products.id       |
| description     | VARCHAR                |                      | Item description               |
| qty             | INTEGER                |                      | Quantity                        |
| unit_price      | DECIMAL(19,2)          |                      | Price per unit                  |
| line_total      | DECIMAL(19,2)          |                      | Total line amount               |

**Indexes**:
- Primary Key: `id`
- Foreign Keys: `order_id` → `orders.id`, `product_id` → `products.id`

**Relationships**:
- Many-to-One with `orders`
- Many-to-One with `products`

---

### 10. invoices

Stores invoice information generated from orders.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated invoice ID      |
| client_id       | BIGINT                 | FOREIGN KEY          | Reference to clients.id        |
| quotation_id    | BIGINT                 | FOREIGN KEY          | Reference to quotations.id     |
| order_id        | BIGINT                 | FOREIGN KEY          | Reference to orders.id         |
| status          | VARCHAR                | NOT NULL, DEFAULT 'PENDING'| Invoice status (enum)      |
| issue_date      | DATE                   |                      | Invoice issue date             |
| due_date        | DATE                   |                      | Payment due date               |
| subtotal        | DECIMAL(19,2)          | NOT NULL, DEFAULT 0  | Invoice subtotal               |
| amount_paid     | DECIMAL(19,2)          | NOT NULL, DEFAULT 0  | Amount paid so far             |
| created_at      | TIMESTAMP              | DEFAULT NOW()        | Invoice creation timestamp     |

**Indexes**:
- Primary Key: `id`
- Foreign Keys: `client_id` → `clients.id`, `quotation_id` → `quotations.id`, `order_id` → `orders.id`

**Relationships**:
- Many-to-One with `clients`
- Many-to-One with `quotations`
- Many-to-One with `orders`
- One-to-Many with `invoice_items`

**Status Values** (InvoiceStatus enum):
- `PENDING` - Invoice issued, awaiting payment
- `PAID` - Fully paid
- `PARTIALLY_PAID` - Partially paid
- `OVERDUE` - Past due date, unpaid
- `CANCELLED` - Invoice cancelled

---

### 11. invoice_items

Stores individual line items within an invoice.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated item ID         |
| invoice_id      | BIGINT                 | FOREIGN KEY, NOT NULL| Reference to invoices.id       |
| product_id      | BIGINT                 | FOREIGN KEY, NOT NULL| Reference to products.id       |
| description     | VARCHAR                |                      | Item description               |
| qty             | INTEGER                | NOT NULL             | Quantity                        |
| unit_price      | DECIMAL(19,2)          | NOT NULL             | Price per unit                  |
| line_total      | DECIMAL(19,2)          | NOT NULL             | Total line amount               |

**Indexes**:
- Primary Key: `id`
- Foreign Keys: `invoice_id` → `invoices.id`, `product_id` → `products.id`

**Relationships**:
- Many-to-One with `invoices`
- Many-to-One with `products`

---

### 12. audit_log

Stores audit trail information for all system actions.

**Columns**:

| Column Name     | Data Type              | Constraints          | Description                    |
|-----------------|------------------------|----------------------|--------------------------------|
| id              | BIGSERIAL              | PRIMARY KEY, NOT NULL| Auto-generated log ID          |
| user_id         | BIGINT                 | FOREIGN KEY          | Reference to users.id          |
| entity_name     | VARCHAR                |                      | Entity type (e.g., "User", "Product")|
| entity_id       | BIGINT                 |                      | ID of the modified entity      |
| action          | VARCHAR                |                      | Action performed (CREATE, UPDATE, DELETE)|
| description     | TEXT                   |                      | Detailed description           |
| created_at      | TIMESTAMP              | DEFAULT NOW()        | Action timestamp               |

**Indexes**:
- Primary Key: `id`
- Foreign Key: `user_id` → `users.id`

**Relationships**:
- Many-to-One with `users`

---

## Relationships Summary

### One-to-One Relationships
1. **users ↔ suppliers**: Each user can have one supplier profile
2. **quotations ↔ quote_acceptance**: Each quotation can have many acceptance records (one per client)

### One-to-Many Relationships
1. **suppliers → products**: One supplier has many products
2. **clients → quotations**: One client receives many quotations
3. **clients → orders**: One client places many orders
4. **clients → invoices**: One client receives many invoices
5. **quotations → quotation_items**: One quotation contains many items
6. **quotations → orders**: One quotation can generate many orders
7. **quotations → invoices**: One quotation can generate many invoices
8. **orders → order_items**: One order contains many items
9. **orders → invoices**: One order can generate many invoices
10. **invoices → invoice_items**: One invoice contains many items
11. **products → quotation_items**: One product appears in many quotation items
12. **products → order_items**: One product appears in many order items
13. **products → invoice_items**: One product appears in many invoice items
14. **users → audit_log**: One user performs many actions

---

## Enumerations

### QuotationStatus
- `DRAFT` - Quotation is in draft state
- `SENT` - Quotation has been sent to client
- `ACCEPTED` - Quotation has been accepted
- `REJECTED` - Quotation has been rejected
- `EXPIRED` - Quotation has expired

### OrderStatus
- `PENDING` - Order is pending approval
- `ACCEPTED` - Order has been accepted
- `REJECTED` - Order has been rejected
- `FULFILLED` - Order has been fulfilled
- `CANCELLED` - Order has been cancelled

### InvoiceStatus
- `PENDING` - Invoice is pending payment
- `PAID` - Invoice is fully paid
- `PARTIALLY_PAID` - Invoice is partially paid
- `OVERDUE` - Invoice payment is overdue
- `CANCELLED` - Invoice has been cancelled

### User Role
- `SUPPLIER` - User is a supplier
- `CLIENT` - User is a client (restaurant/supermarket)

---

## Constraints and Business Rules

1. **Email Uniqueness**: Both `users.email` and `clients.email` must be unique
2. **Quotation Number Uniqueness**: `quotations.quote_number` must be unique
3. **Password Security**: Passwords are hashed using BCrypt before storage
4. **Cascade Deletes**: Deleting a parent entity (quotation, order, invoice) cascades to delete child items
5. **Soft Deletes**: Users can be deactivated (active = false) without deletion
6. **Audit Trail**: All create, update, and delete operations are logged in `audit_log`

---

## Indexes

### Primary Keys
All tables have an auto-incrementing `id` column as primary key.

### Unique Constraints
- `users.email`
- `clients.email`
- `quotations.quote_number`
- `suppliers.user_id`
- `quote_acceptance.(quotation_id, client_id)`  // one acceptance per quotation per client

### Foreign Key Indexes
All foreign key columns are indexed for query performance.

---

## Database Migration

The application uses Hibernate's automatic schema generation:
- **Mode**: `update` (development)
- **Behavior**: Automatically creates/updates tables on application startup
- **Production Recommendation**: Use `validate` mode and manage migrations with Flyway or Liquibase

---

**Last Updated**: December 2025

