# SmartStore

A Java 17 terminal e-commerce application backed by PostgreSQL. Manage customers, products, categories, and orders through a menu-driven CLI. Built for Database Systems course 10127.

## Tech Stack

- Java 17
- Maven (build + fat JAR)
- PostgreSQL + JDBC 42.7.3
- JUnit 5 (integration tests against real DB)

## Architecture

Four-layer DAO pattern:

```
ui/          Terminal menus — Scanner I/O only, zero SQL
dao/         All JDBC + SQL logic, zero print statements
model/       Plain Java POJOs
db/          Connection singleton
```

## Database Schema

![ERD](ERD.png)

Five tables:

```
Category ──< Product ──< OrderItem >── Order >── Customer
```

A trigger (`trg_decrease_stock`) automatically decrements `product.stock_qty` on every `order_item` INSERT, keeping stock accurate even on direct DB writes.

## Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL running locally

## Setup

**1. Create databases and apply schema:**

```bash
psql -d postgres -c "CREATE DATABASE smartstore;"
psql -d postgres -c "CREATE DATABASE smartstore_test;"
psql -d smartstore -f sql/schema.sql
psql -d smartstore_test -f sql/schema.sql
psql -d smartstore -f sql/views.sql
```

**2. Build:**

```bash
mvn package -DskipTests
```

**3. Run:**

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore DB_USER=shaishargal java -jar target/smartstore-1.0.0.jar
```

Replace `shaishargal` with your PostgreSQL username (run `whoami` to find it). By default connects to `jdbc:postgresql://localhost:5432/smartstore` with the OS user and no password. Override with environment variables:

| Variable | Default |
|----------|---------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/smartstore` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | *(empty)* |

## Menu Structure

```
Main Menu
├── 1. Customers    — add, update, delete, search, list
├── 2. Products     — add, update, delete, search, list, manage categories
├── 3. Orders       — place order, update status, view details, search
├── 4. Reports
│   ├── Products with category
│   ├── Orders for a customer
│   ├── Top 5 best-selling products
│   ├── High spenders (above threshold)
│   ├── Low stock products (< 10)
│   ├── Pending orders
│   ├── Revenue by category
│   ├── Monthly revenue
│   ├── Full order details
│   └── Customers with no orders
└── 0. Exit
```

## Running Tests

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore_test \
DB_USER=<your-pg-user> \
mvn test
```

14 tests covering CustomerDAO (insert, find, update, delete, email lookup, duplicate constraint) and ProductDAO (insert, find, category filter, low-stock boundary, update, delete).

## Project Structure

```
SmartStore/
├── pom.xml
├── sql/
│   ├── schema.sql        DDL for all 5 tables + trigger
│   ├── create_db.sql     One-shot DB init script
│   └── queries.sql       10 analytical queries
└── src/
    ├── main/java/com/smartstore/
    │   ├── Main.java
    │   ├── db/DatabaseConnection.java
    │   ├── model/          Customer, Category, Product, Order, OrderItem
    │   ├── dao/            CustomerDAO, CategoryDAO, ProductDAO, OrderDAO, ReportDAO
    │   └── ui/             MainMenu, CustomerMenu, ProductMenu, OrderMenu, ReportMenu
    └── test/java/com/smartstore/
        ├── CustomerDAOTest.java
        └── ProductDAOTest.java
```
