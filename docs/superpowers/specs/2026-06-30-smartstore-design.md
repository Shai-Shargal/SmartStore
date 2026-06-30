# SmartStore — Design Spec
Date: 2026-06-30
Course: Database Systems 10127

## Overview
A Java terminal application for an e-commerce platform backed by PostgreSQL. The user
(operator) can manage customers, products, categories, and orders through a menu-driven
CLI. All data access goes through JDBC — no arrays or file storage.

## Tech Stack
- Java 17
- Maven (dependency management, build)
- PostgreSQL + PostgreSQL JDBC driver
- JUnit 5 (unit tests for DAO layer)

## Architecture

**Pattern: DAO (Data Access Object)**

| Layer | Package | Responsibility |
|-------|---------|---------------|
| UI | `ui/` | Terminal menus, Scanner input |
| DAO | `dao/` | All SQL / JDBC logic |
| Model | `model/` | Plain Java POJOs |
| DB | `db/` | Connection singleton |

Zero SQL in the UI layer. Zero print statements in the DAO layer.

## Database Design

### ERD (5 entities)
```
Category ──< Product ──< OrderItem >── Order >── Customer
```

### Tables

**customer**
```sql
customer_id   SERIAL PRIMARY KEY
first_name    VARCHAR(50) NOT NULL
last_name     VARCHAR(50) NOT NULL
email         VARCHAR(100) UNIQUE NOT NULL
phone         VARCHAR(20)
street        VARCHAR(100)
city          VARCHAR(50)
country       VARCHAR(50)
```

**category**
```sql
category_id   SERIAL PRIMARY KEY
name          VARCHAR(50) UNIQUE NOT NULL
description   TEXT
```

**product**
```sql
product_id    SERIAL PRIMARY KEY
name          VARCHAR(100) NOT NULL
description   TEXT
price         NUMERIC(10,2) NOT NULL CHECK (price >= 0)
stock_qty     INT NOT NULL DEFAULT 0 CHECK (stock_qty >= 0)
category_id   INT REFERENCES category(category_id)
```

**order**
```sql
order_id      SERIAL PRIMARY KEY
customer_id   INT REFERENCES customer(customer_id)
order_date    TIMESTAMP DEFAULT NOW()
status        VARCHAR(20) DEFAULT 'pending'
total_amount  NUMERIC(10,2) DEFAULT 0
```

**order_item**
```sql
order_item_id SERIAL PRIMARY KEY
order_id      INT REFERENCES order(order_id)
product_id    INT REFERENCES product(product_id)
quantity      INT NOT NULL CHECK (quantity > 0)
unit_price    NUMERIC(10,2) NOT NULL
```

`unit_price` is a snapshot of the product price at time of order — prevents historical
orders from changing if a product's price is updated later.

### Normalization (3NF)
- All non-key attributes depend only on the primary key of their table.
- Address fields (street, city, country) are facts about the Customer — no transitive
  dependency, 3NF compliant.
- `unit_price` in `order_item` is intentional denormalization for data integrity, not a
  3NF violation (it records a historical fact, not a derived value).

### Bonus Trigger
Automatically decrease `product.stock_qty` when an `OrderItem` is inserted.
Guarantees stock accuracy even if rows are inserted directly into the DB, bypassing Java.

## SQL Queries (10 required)

1. All products with their category name (JOIN)
2. All orders for a specific customer
3. Top 5 best-selling products by total quantity sold
4. Customers who spent more than a given amount (aggregate + HAVING)
5. Products with low stock (qty < 10)
6. All orders with status = 'pending'
7. Total revenue per category (JOIN + GROUP BY)
8. Monthly revenue report (DATE_TRUNC + GROUP BY)
9. Full order details — customer + items + products (multi-table JOIN)
10. Customers who have never placed an order (LEFT JOIN + IS NULL)

## Project Structure

```
SmartStore/
├── pom.xml
├── README.md
├── .gitignore
├── sql/
│   ├── create_db.sql
│   └── queries.sql
├── src/
│   ├── main/java/com/smartstore/
│   │   ├── Main.java
│   │   ├── db/DatabaseConnection.java
│   │   ├── model/
│   │   │   ├── Customer.java
│   │   │   ├── Category.java
│   │   │   ├── Product.java
│   │   │   ├── Order.java
│   │   │   └── OrderItem.java
│   │   ├── dao/
│   │   │   ├── CustomerDAO.java
│   │   │   ├── CategoryDAO.java
│   │   │   ├── ProductDAO.java
│   │   │   └── OrderDAO.java
│   │   └── ui/
│   │       ├── MainMenu.java
│   │       ├── CustomerMenu.java
│   │       ├── ProductMenu.java
│   │       └── OrderMenu.java
│   └── test/java/com/smartstore/
│       ├── CustomerDAOTest.java
│       └── ProductDAOTest.java
└── docs/
    └── erd.png
```

## Terminal Menu Flow

```
Main Menu
├── 1. Customers
│   ├── Add customer
│   ├── Update customer
│   ├── Delete customer
│   └── Search customers
├── 2. Products
│   ├── Add product
│   ├── Update product
│   ├── Delete product
│   └── Search products
├── 3. Orders
│   ├── Place new order
│   ├── Update order status
│   ├── View order details
│   └── Search orders
├── 4. Reports (SQL queries)
│   ├── Best-selling products
│   ├── Revenue by category
│   ├── Monthly revenue
│   ├── Low stock products
│   ├── Customers with no orders
│   └── ...
└── 0. Exit
```

## Testing
JUnit 5 tests cover the DAO layer:
- `CustomerDAOTest` — insert, find, update, delete
- `ProductDAOTest` — insert, find, update, delete, low-stock query

Tests run against a real local PostgreSQL test database (not mocks).

## Deliverables (per assignment)
- [ ] Presentation slides (5 slides: names, description, ERD, tables, extras)
- [ ] Original + new Java programs
- [ ] `sql/create_db.sql`
- [ ] `sql/queries.sql`
- [ ] AI reflection document
