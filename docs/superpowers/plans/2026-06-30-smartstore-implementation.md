# SmartStore Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a Java 17 terminal CRUD application for an e-commerce platform backed by PostgreSQL, following the DAO pattern.

**Architecture:** Four-layer DAO architecture — `ui/` handles Scanner I/O, `dao/` owns all JDBC/SQL, `model/` holds plain POJOs, `db/` holds the connection singleton. No SQL in UI, no print statements in DAO.

**Tech Stack:** Java 17, Maven, PostgreSQL, PostgreSQL JDBC driver 42.x, JUnit 5

## Global Constraints

- Java 17 source/target
- No SQL anywhere in `ui/` or `model/` packages
- No `System.out` / `System.err` anywhere in `dao/` or `db/` packages
- All DB config read from environment variables (fall back to localhost defaults)
- Tests hit a real local PostgreSQL database named `smartstore_test`
- `unit_price` in `order_item` is always a snapshot of `product.price` at order time

---

## File Map

| File | Responsibility |
|------|---------------|
| `pom.xml` | Maven build, JDBC + JUnit 5 deps |
| `.gitignore` | Ignore target/, IDE files |
| `sql/create_db.sql` | DDL for all 5 tables + stock trigger |
| `sql/queries.sql` | 10 named analytical queries |
| `src/main/.../db/DatabaseConnection.java` | Connection singleton |
| `src/main/.../model/Customer.java` | Customer POJO |
| `src/main/.../model/Category.java` | Category POJO |
| `src/main/.../model/Product.java` | Product POJO |
| `src/main/.../model/Order.java` | Order POJO |
| `src/main/.../model/OrderItem.java` | OrderItem POJO |
| `src/main/.../dao/CustomerDAO.java` | Customer CRUD |
| `src/main/.../dao/CategoryDAO.java` | Category CRUD |
| `src/main/.../dao/ProductDAO.java` | Product CRUD + low-stock query |
| `src/main/.../dao/OrderDAO.java` | Place order, update status, queries |
| `src/main/.../dao/ReportDAO.java` | 10 analytical queries |
| `src/main/.../ui/MainMenu.java` | Top-level menu loop |
| `src/main/.../ui/CustomerMenu.java` | Customer sub-menu |
| `src/main/.../ui/ProductMenu.java` | Product sub-menu |
| `src/main/.../ui/OrderMenu.java` | Order sub-menu |
| `src/main/.../ui/ReportMenu.java` | Reports sub-menu |
| `src/main/.../Main.java` | Entry point |
| `src/test/.../CustomerDAOTest.java` | insert/find/update/delete |
| `src/test/.../ProductDAOTest.java` | insert/find/update/delete/low-stock |

---

## Task 1: Maven Project Scaffold

**Files:**
- Create: `pom.xml`
- Create: `.gitignore`
- Create: `src/main/java/com/smartstore/.gitkeep` (directory scaffold)
- Create: `src/test/java/com/smartstore/.gitkeep`

**Interfaces:**
- Produces: buildable Maven project; `mvn compile` succeeds

- [ ] **Step 1: Initialize git repo**

```bash
cd /Users/shaishargal/SmartStore
git init
```

- [ ] **Step 2: Create pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.smartstore</groupId>
  <artifactId>smartstore</artifactId>
  <version>1.0.0</version>
  <packaging>jar</packaging>

  <properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <dependencies>
    <!-- PostgreSQL JDBC -->
    <dependency>
      <groupId>org.postgresql</groupId>
      <artifactId>postgresql</artifactId>
      <version>42.7.3</version>
    </dependency>

    <!-- JUnit 5 -->
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>5.10.2</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <!-- Run tests with JUnit 5 -->
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>3.2.5</version>
      </plugin>

      <!-- Fat JAR for easy execution -->
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-shade-plugin</artifactId>
        <version>3.5.2</version>
        <executions>
          <execution>
            <phase>package</phase>
            <goals><goal>shade</goal></goals>
            <configuration>
              <transformers>
                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                  <mainClass>com.smartstore.Main</mainClass>
                </transformer>
              </transformers>
            </configuration>
          </execution>
        </executions>
      </plugin>
    </plugins>
  </build>
</project>
```

- [ ] **Step 3: Create .gitignore**

```
target/
*.class
*.iml
.idea/
.vscode/
*.DS_Store
```

- [ ] **Step 4: Create source directory structure**

```bash
mkdir -p src/main/java/com/smartstore/{db,model,dao,ui}
mkdir -p src/test/java/com/smartstore
mkdir -p sql docs
```

- [ ] **Step 5: Verify build**

```bash
mvn compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 6: Commit**

```bash
git add pom.xml .gitignore src/ sql/ docs/
git commit -m "chore: scaffold Maven project structure"
```

---

## Task 2: SQL Schema + Trigger

**Files:**
- Create: `sql/create_db.sql`

**Interfaces:**
- Produces: `smartstore` and `smartstore_test` databases with all 5 tables + trigger

- [ ] **Step 1: Write create_db.sql**

```sql
-- sql/create_db.sql
-- Run once per environment:
--   psql -U postgres -f sql/create_db.sql

\c postgres

DROP DATABASE IF EXISTS smartstore;
CREATE DATABASE smartstore;

DROP DATABASE IF EXISTS smartstore_test;
CREATE DATABASE smartstore_test;

-- ============================================================
-- Apply schema to both databases
-- ============================================================
\c smartstore
\i sql/schema.sql

\c smartstore_test
\i sql/schema.sql
```

- [ ] **Step 2: Write sql/schema.sql (shared DDL)**

```sql
-- sql/schema.sql
-- Shared DDL applied to both smartstore and smartstore_test

CREATE TABLE IF NOT EXISTS customer (
    customer_id  SERIAL PRIMARY KEY,
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50)  NOT NULL,
    email        VARCHAR(100) UNIQUE NOT NULL,
    phone        VARCHAR(20),
    street       VARCHAR(100),
    city         VARCHAR(50),
    country      VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS category (
    category_id  SERIAL PRIMARY KEY,
    name         VARCHAR(50) UNIQUE NOT NULL,
    description  TEXT
);

CREATE TABLE IF NOT EXISTS product (
    product_id   SERIAL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    description  TEXT,
    price        NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    stock_qty    INT NOT NULL DEFAULT 0 CHECK (stock_qty >= 0),
    category_id  INT REFERENCES category(category_id)
);

CREATE TABLE IF NOT EXISTS "order" (
    order_id      SERIAL PRIMARY KEY,
    customer_id   INT REFERENCES customer(customer_id),
    order_date    TIMESTAMP DEFAULT NOW(),
    status        VARCHAR(20) DEFAULT 'pending',
    total_amount  NUMERIC(10,2) DEFAULT 0
);

CREATE TABLE IF NOT EXISTS order_item (
    order_item_id SERIAL PRIMARY KEY,
    order_id      INT REFERENCES "order"(order_id),
    product_id    INT REFERENCES product(product_id),
    quantity      INT NOT NULL CHECK (quantity > 0),
    unit_price    NUMERIC(10,2) NOT NULL
);

-- Trigger: decrement stock when an order_item is inserted
CREATE OR REPLACE FUNCTION decrease_stock()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE product
    SET stock_qty = stock_qty - NEW.quantity
    WHERE product_id = NEW.product_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_decrease_stock ON order_item;
CREATE TRIGGER trg_decrease_stock
AFTER INSERT ON order_item
FOR EACH ROW EXECUTE FUNCTION decrease_stock();
```

- [ ] **Step 3: Apply schema**

```bash
psql -U postgres -c "DROP DATABASE IF EXISTS smartstore; CREATE DATABASE smartstore;"
psql -U postgres -c "DROP DATABASE IF EXISTS smartstore_test; CREATE DATABASE smartstore_test;"
psql -U postgres -d smartstore -f sql/schema.sql
psql -U postgres -d smartstore_test -f sql/schema.sql
```
Expected: no errors, all CREATE TABLE / CREATE TRIGGER messages

- [ ] **Step 4: Verify trigger exists**

```bash
psql -U postgres -d smartstore -c "\dT+"
psql -U postgres -d smartstore -c "SELECT trigger_name FROM information_schema.triggers WHERE event_object_table = 'order_item';"
```
Expected: `trg_decrease_stock` listed

- [ ] **Step 5: Commit**

```bash
git add sql/
git commit -m "feat(sql): add schema DDL with 5 tables and stock trigger"
```

---

## Task 3: DatabaseConnection Singleton

**Files:**
- Create: `src/main/java/com/smartstore/db/DatabaseConnection.java`

**Interfaces:**
- Produces: `DatabaseConnection.getInstance(): Connection`, `DatabaseConnection.close(): void`
- Consumes: env vars `DB_URL`, `DB_USER`, `DB_PASSWORD` (falls back to localhost defaults)

- [ ] **Step 1: Write DatabaseConnection.java**

```java
package com.smartstore.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = System.getenv().getOrDefault(
        "DB_URL", "jdbc:postgresql://localhost:5432/smartstore");
    private static final String USER = System.getenv().getOrDefault(
        "DB_USER", "postgres");
    private static final String PASSWORD = System.getenv().getOrDefault(
        "DB_PASSWORD", "");

    private static Connection instance;

    private DatabaseConnection() {}

    public static Connection getInstance() throws SQLException {
        if (instance == null || instance.isClosed()) {
            instance = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return instance;
    }

    public static void close() throws SQLException {
        if (instance != null && !instance.isClosed()) {
            instance.close();
        }
    }
}
```

- [ ] **Step 2: Compile**

```bash
mvn compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/smartstore/db/
git commit -m "feat(db): add DatabaseConnection singleton"
```

---

## Task 4: Model POJOs

**Files:**
- Create: `src/main/java/com/smartstore/model/Customer.java`
- Create: `src/main/java/com/smartstore/model/Category.java`
- Create: `src/main/java/com/smartstore/model/Product.java`
- Create: `src/main/java/com/smartstore/model/Order.java`
- Create: `src/main/java/com/smartstore/model/OrderItem.java`

**Interfaces:**
- Produces: plain Java POJOs with all-args constructor, getters, setters, `toString()`

- [ ] **Step 1: Write Customer.java**

```java
package com.smartstore.model;

public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String street;
    private String city;
    private String country;

    public Customer() {}

    public Customer(int customerId, String firstName, String lastName, String email,
                    String phone, String street, String city, String country) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.street = street;
        this.city = city;
        this.country = country;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s <%s> | %s, %s, %s | %s",
            customerId, firstName, lastName, email, street, city, country, phone);
    }
}
```

- [ ] **Step 2: Write Category.java**

```java
package com.smartstore.model;

public class Category {
    private int categoryId;
    private String name;
    private String description;

    public Category() {}

    public Category(int categoryId, String name, String description) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return String.format("[%d] %s — %s", categoryId, name, description);
    }
}
```

- [ ] **Step 3: Write Product.java**

```java
package com.smartstore.model;

import java.math.BigDecimal;

public class Product {
    private int productId;
    private String name;
    private String description;
    private BigDecimal price;
    private int stockQty;
    private int categoryId;

    public Product() {}

    public Product(int productId, String name, String description,
                   BigDecimal price, int stockQty, int categoryId) {
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQty = stockQty;
        this.categoryId = categoryId;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    @Override
    public String toString() {
        return String.format("[%d] %s | $%s | Stock: %d | Cat: %d",
            productId, name, price, stockQty, categoryId);
    }
}
```

- [ ] **Step 4: Write Order.java**

```java
package com.smartstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private int orderId;
    private int customerId;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;

    public Order() {}

    public Order(int orderId, int customerId, LocalDateTime orderDate,
                 String status, BigDecimal totalAmount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    @Override
    public String toString() {
        return String.format("[%d] Customer #%d | %s | %s | $%s",
            orderId, customerId, orderDate, status, totalAmount);
    }
}
```

- [ ] **Step 5: Write OrderItem.java**

```java
package com.smartstore.model;

import java.math.BigDecimal;

public class OrderItem {
    private int orderItemId;
    private int orderId;
    private int productId;
    private int quantity;
    private BigDecimal unitPrice;

    public OrderItem() {}

    public OrderItem(int orderItemId, int orderId, int productId,
                     int quantity, BigDecimal unitPrice) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getOrderItemId() { return orderItemId; }
    public void setOrderItemId(int orderItemId) { this.orderItemId = orderItemId; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        return String.format("  Product #%d x%d @ $%s", productId, quantity, unitPrice);
    }
}
```

- [ ] **Step 6: Compile**

```bash
mvn compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 7: Commit**

```bash
git add src/main/java/com/smartstore/model/
git commit -m "feat(model): add 5 POJO model classes"
```

---

## Task 5: CustomerDAO + CustomerDAOTest

**Files:**
- Create: `src/main/java/com/smartstore/dao/CustomerDAO.java`
- Create: `src/test/java/com/smartstore/CustomerDAOTest.java`

**Interfaces:**
- Consumes: `DatabaseConnection.getInstance(): Connection`, `Customer` POJO
- Produces:
  - `CustomerDAO.insert(Customer): int` — returns generated customer_id
  - `CustomerDAO.findById(int): Optional<Customer>`
  - `CustomerDAO.findAll(): List<Customer>`
  - `CustomerDAO.findByEmail(String): Optional<Customer>`
  - `CustomerDAO.update(Customer): boolean`
  - `CustomerDAO.delete(int): boolean`

- [ ] **Step 1: Write the failing tests first**

```java
// src/test/java/com/smartstore/CustomerDAOTest.java
package com.smartstore;

import com.smartstore.dao.CustomerDAO;
import com.smartstore.db.DatabaseConnection;
import com.smartstore.model.Customer;
import org.junit.jupiter.api.*;
import java.sql.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CustomerDAOTest {

    private static CustomerDAO dao;
    private static int savedId;

    @BeforeAll
    static void setUp() throws SQLException {
        // Tests connect to smartstore_test via env var DB_URL
        dao = new CustomerDAO();
        // Clean slate
        try (Connection c = DatabaseConnection.getInstance();
             Statement s = c.createStatement()) {
            s.execute("DELETE FROM order_item");
            s.execute("DELETE FROM \"order\"");
            s.execute("DELETE FROM customer");
        }
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    void insert_validCustomer_returnsGeneratedId() throws SQLException {
        Customer c = new Customer(0, "Alice", "Smith", "alice@test.com",
            "050-1111", "1 Main St", "Tel Aviv", "Israel");
        savedId = dao.insert(c);
        assertTrue(savedId > 0);
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    void findById_existingId_returnsCustomer() throws SQLException {
        Optional<Customer> result = dao.findById(savedId);
        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().getFirstName());
        assertEquals("alice@test.com", result.get().getEmail());
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    void findByEmail_existingEmail_returnsCustomer() throws SQLException {
        Optional<Customer> result = dao.findByEmail("alice@test.com");
        assertTrue(result.isPresent());
        assertEquals(savedId, result.get().getCustomerId());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    void update_validCustomer_returnsTrue() throws SQLException {
        Customer updated = new Customer(savedId, "Alice", "Jones", "alice@test.com",
            "050-2222", "2 Side St", "Haifa", "Israel");
        assertTrue(dao.update(updated));
        Optional<Customer> result = dao.findById(savedId);
        assertTrue(result.isPresent());
        assertEquals("Jones", result.get().getLastName());
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    void delete_existingId_returnsTrue() throws SQLException {
        assertTrue(dao.delete(savedId));
        assertTrue(dao.findById(savedId).isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    void findById_nonExistentId_returnsEmpty() throws SQLException {
        assertTrue(dao.findById(999999).isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    void insert_duplicateEmail_throwsSQLException() {
        assertThrows(SQLException.class, () -> {
            Customer c1 = new Customer(0, "Bob", "A", "dup@test.com", null, null, null, null);
            Customer c2 = new Customer(0, "Bob", "B", "dup@test.com", null, null, null, null);
            dao.insert(c1);
            dao.insert(c2);
        });
    }
}
```

- [ ] **Step 2: Run tests — expect compilation failure**

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore_test \
  mvn test -Dtest=CustomerDAOTest 2>&1 | tail -20
```
Expected: compile error — `CustomerDAO` not found

- [ ] **Step 3: Write CustomerDAO.java**

```java
package com.smartstore.dao;

import com.smartstore.db.DatabaseConnection;
import com.smartstore.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerDAO {

    public int insert(Customer c) throws SQLException {
        String sql = "INSERT INTO customer (first_name, last_name, email, phone, street, city, country) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING customer_id";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getLastName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getStreet());
            ps.setString(6, c.getCity());
            ps.setString(7, c.getCountry());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Optional<Customer> findById(int id) throws SQLException {
        String sql = "SELECT * FROM customer WHERE customer_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        }
    }

    public Optional<Customer> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM customer WHERE email = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        }
    }

    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customer ORDER BY customer_id";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean update(Customer c) throws SQLException {
        String sql = "UPDATE customer SET first_name=?, last_name=?, email=?, " +
                     "phone=?, street=?, city=?, country=? WHERE customer_id=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getLastName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getStreet());
            ps.setString(6, c.getCity());
            ps.setString(7, c.getCountry());
            ps.setInt(8, c.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(
            rs.getInt("customer_id"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("street"),
            rs.getString("city"),
            rs.getString("country")
        );
    }
}
```

- [ ] **Step 4: Run tests — expect all pass**

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore_test \
  mvn test -Dtest=CustomerDAOTest
```
Expected: `Tests run: 7, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/smartstore/dao/CustomerDAO.java \
        src/test/java/com/smartstore/CustomerDAOTest.java
git commit -m "feat(dao): add CustomerDAO with full CRUD + tests"
```

---

## Task 6: CategoryDAO

**Files:**
- Create: `src/main/java/com/smartstore/dao/CategoryDAO.java`

**Interfaces:**
- Consumes: `DatabaseConnection.getInstance()`, `Category` POJO
- Produces:
  - `CategoryDAO.insert(Category): int`
  - `CategoryDAO.findAll(): List<Category>`
  - `CategoryDAO.findById(int): Optional<Category>`
  - `CategoryDAO.update(Category): boolean`
  - `CategoryDAO.delete(int): boolean`

- [ ] **Step 1: Write CategoryDAO.java**

```java
package com.smartstore.dao;

import com.smartstore.db.DatabaseConnection;
import com.smartstore.model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDAO {

    public int insert(Category c) throws SQLException {
        String sql = "INSERT INTO category (name, description) VALUES (?, ?) RETURNING category_id";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getDescription());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Optional<Category> findById(int id) throws SQLException {
        String sql = "SELECT * FROM category WHERE category_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        }
    }

    public List<Category> findAll() throws SQLException {
        List<Category> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM category ORDER BY category_id")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public boolean update(Category c) throws SQLException {
        String sql = "UPDATE category SET name=?, description=? WHERE category_id=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getDescription());
            ps.setInt(3, c.getCategoryId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM category WHERE category_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Category map(ResultSet rs) throws SQLException {
        return new Category(
            rs.getInt("category_id"),
            rs.getString("name"),
            rs.getString("description")
        );
    }
}
```

- [ ] **Step 2: Compile**

```bash
mvn compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/smartstore/dao/CategoryDAO.java
git commit -m "feat(dao): add CategoryDAO with full CRUD"
```

---

## Task 7: ProductDAO + ProductDAOTest

**Files:**
- Create: `src/main/java/com/smartstore/dao/ProductDAO.java`
- Create: `src/test/java/com/smartstore/ProductDAOTest.java`

**Interfaces:**
- Consumes: `DatabaseConnection.getInstance()`, `Product` POJO
- Produces:
  - `ProductDAO.insert(Product): int`
  - `ProductDAO.findById(int): Optional<Product>`
  - `ProductDAO.findAll(): List<Product>`
  - `ProductDAO.findByCategory(int): List<Product>`
  - `ProductDAO.findLowStock(int threshold): List<Product>`
  - `ProductDAO.update(Product): boolean`
  - `ProductDAO.delete(int): boolean`

- [ ] **Step 1: Write the failing tests**

```java
// src/test/java/com/smartstore/ProductDAOTest.java
package com.smartstore;

import com.smartstore.dao.CategoryDAO;
import com.smartstore.dao.ProductDAO;
import com.smartstore.db.DatabaseConnection;
import com.smartstore.model.Category;
import com.smartstore.model.Product;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductDAOTest {

    private static ProductDAO dao;
    private static int savedProductId;
    private static int categoryId;

    @BeforeAll
    static void setUp() throws SQLException {
        dao = new ProductDAO();
        try (Connection c = DatabaseConnection.getInstance();
             Statement s = c.createStatement()) {
            s.execute("DELETE FROM order_item");
            s.execute("DELETE FROM \"order\"");
            s.execute("DELETE FROM product");
            s.execute("DELETE FROM category");
        }
        categoryId = new CategoryDAO().insert(new Category(0, "Electronics", "Gadgets"));
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    void insert_validProduct_returnsGeneratedId() throws SQLException {
        Product p = new Product(0, "Laptop", "Gaming laptop", new BigDecimal("2999.99"), 5, categoryId);
        savedProductId = dao.insert(p);
        assertTrue(savedProductId > 0);
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    void findById_existingId_returnsProduct() throws SQLException {
        Optional<Product> result = dao.findById(savedProductId);
        assertTrue(result.isPresent());
        assertEquals("Laptop", result.get().getName());
        assertEquals(new BigDecimal("2999.99"), result.get().getPrice());
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    void findByCategory_validCategoryId_returnsProducts() throws SQLException {
        List<Product> results = dao.findByCategory(categoryId);
        assertFalse(results.isEmpty());
        assertEquals(savedProductId, results.get(0).getProductId());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    void findLowStock_thresholdAboveQty_returnsProduct() throws SQLException {
        List<Product> lowStock = dao.findLowStock(10);
        assertTrue(lowStock.stream().anyMatch(p -> p.getProductId() == savedProductId));
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    void findLowStock_thresholdBelowQty_excludesProduct() throws SQLException {
        List<Product> lowStock = dao.findLowStock(3);
        assertTrue(lowStock.stream().noneMatch(p -> p.getProductId() == savedProductId));
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    void update_validProduct_returnsTrue() throws SQLException {
        Product updated = new Product(savedProductId, "Laptop Pro", "Updated", new BigDecimal("3499.99"), 5, categoryId);
        assertTrue(dao.update(updated));
        assertEquals("Laptop Pro", dao.findById(savedProductId).get().getName());
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    void delete_existingId_returnsTrue() throws SQLException {
        assertTrue(dao.delete(savedProductId));
        assertTrue(dao.findById(savedProductId).isEmpty());
    }
}
```

- [ ] **Step 2: Run — expect compile error**

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore_test \
  mvn test -Dtest=ProductDAOTest 2>&1 | tail -10
```
Expected: compile error — `ProductDAO` not found

- [ ] **Step 3: Write ProductDAO.java**

```java
package com.smartstore.dao;

import com.smartstore.db.DatabaseConnection;
import com.smartstore.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAO {

    public int insert(Product p) throws SQLException {
        String sql = "INSERT INTO product (name, description, price, stock_qty, category_id) " +
                     "VALUES (?, ?, ?, ?, ?) RETURNING product_id";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrice());
            ps.setInt(4, p.getStockQty());
            ps.setInt(5, p.getCategoryId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Optional<Product> findById(int id) throws SQLException {
        String sql = "SELECT * FROM product WHERE product_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        }
    }

    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM product ORDER BY product_id")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Product> findByCategory(int categoryId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM product WHERE category_id = ? ORDER BY product_id";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Product> findLowStock(int threshold) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM product WHERE stock_qty < ? ORDER BY stock_qty";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public boolean update(Product p) throws SQLException {
        String sql = "UPDATE product SET name=?, description=?, price=?, stock_qty=?, category_id=? " +
                     "WHERE product_id=?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrice());
            ps.setInt(4, p.getStockQty());
            ps.setInt(5, p.getCategoryId());
            ps.setInt(6, p.getProductId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM product WHERE product_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
            rs.getInt("product_id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getBigDecimal("price"),
            rs.getInt("stock_qty"),
            rs.getInt("category_id")
        );
    }
}
```

- [ ] **Step 4: Run tests — expect all pass**

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore_test \
  mvn test -Dtest=ProductDAOTest
```
Expected: `Tests run: 7, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/smartstore/dao/ProductDAO.java \
        src/test/java/com/smartstore/ProductDAOTest.java
git commit -m "feat(dao): add ProductDAO with CRUD + low-stock query + tests"
```

---

## Task 8: OrderDAO

**Files:**
- Create: `src/main/java/com/smartstore/dao/OrderDAO.java`

**Interfaces:**
- Consumes: `DatabaseConnection.getInstance()`, `Order` POJO, `OrderItem` POJO, `Product` POJO
- Produces:
  - `OrderDAO.placeOrder(int customerId, List<OrderItem> items): int` — returns order_id; sets unit_price from current product price; updates total_amount; trigger decrements stock
  - `OrderDAO.findById(int): Optional<Order>`
  - `OrderDAO.findByCustomer(int): List<Order>`
  - `OrderDAO.findByStatus(String): List<Order>`
  - `OrderDAO.updateStatus(int orderId, String status): boolean`
  - `OrderDAO.getOrderItems(int orderId): List<OrderItem>`

- [ ] **Step 1: Write OrderDAO.java**

```java
package com.smartstore.dao;

import com.smartstore.db.DatabaseConnection;
import com.smartstore.model.Order;
import com.smartstore.model.OrderItem;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAO {

    public int placeOrder(int customerId, List<OrderItem> items) throws SQLException {
        Connection conn = DatabaseConnection.getInstance();
        conn.setAutoCommit(false);
        try {
            // Insert order shell
            String orderSql = "INSERT INTO \"order\" (customer_id) VALUES (?) RETURNING order_id";
            int orderId;
            try (PreparedStatement ps = conn.prepareStatement(orderSql)) {
                ps.setInt(1, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    orderId = rs.getInt(1);
                }
            }

            // Fetch current product price as unit_price snapshot
            BigDecimal total = BigDecimal.ZERO;
            String priceSql = "SELECT price FROM product WHERE product_id = ?";
            String itemSql = "INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
            for (OrderItem item : items) {
                BigDecimal unitPrice;
                try (PreparedStatement ps = conn.prepareStatement(priceSql)) {
                    ps.setInt(1, item.getProductId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Product not found: " + item.getProductId());
                        unitPrice = rs.getBigDecimal("price");
                    }
                }
                item.setUnitPrice(unitPrice);
                item.setOrderId(orderId);
                try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, item.getProductId());
                    ps.setInt(3, item.getQuantity());
                    ps.setBigDecimal(4, unitPrice);
                    ps.executeUpdate();
                }
                total = total.add(unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())));
            }

            // Update total_amount
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE \"order\" SET total_amount = ? WHERE order_id = ?")) {
                ps.setBigDecimal(1, total);
                ps.setInt(2, orderId);
                ps.executeUpdate();
            }

            conn.commit();
            return orderId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public Optional<Order> findById(int id) throws SQLException {
        String sql = "SELECT * FROM \"order\" WHERE order_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapOrder(rs));
                return Optional.empty();
            }
        }
    }

    public List<Order> findByCustomer(int customerId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM \"order\" WHERE customer_id = ? ORDER BY order_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapOrder(rs));
            }
        }
        return list;
    }

    public List<Order> findByStatus(String status) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM \"order\" WHERE status = ? ORDER BY order_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapOrder(rs));
            }
        }
        return list;
    }

    public boolean updateStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE \"order\" SET status = ? WHERE order_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT * FROM order_item WHERE order_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(
                        rs.getInt("order_item_id"),
                        rs.getInt("order_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("unit_price")
                    ));
                }
            }
        }
        return list;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("order_date");
        return new Order(
            rs.getInt("order_id"),
            rs.getInt("customer_id"),
            ts != null ? ts.toLocalDateTime() : null,
            rs.getString("status"),
            rs.getBigDecimal("total_amount")
        );
    }
}
```

- [ ] **Step 2: Compile**

```bash
mvn compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/smartstore/dao/OrderDAO.java
git commit -m "feat(dao): add OrderDAO with place order, status update, item retrieval"
```

---

## Task 9: ReportDAO + queries.sql

**Files:**
- Create: `src/main/java/com/smartstore/dao/ReportDAO.java`
- Create: `sql/queries.sql`

**Interfaces:**
- Produces: each method returns `List<String>` (formatted rows ready to print)
  - `ReportDAO.productsWithCategory(): List<String>` — Q1
  - `ReportDAO.ordersForCustomer(int): List<String>` — Q2
  - `ReportDAO.top5BestSelling(): List<String>` — Q3
  - `ReportDAO.highSpenders(BigDecimal minAmount): List<String>` — Q4
  - `ReportDAO.lowStockProducts(): List<String>` — Q5
  - `ReportDAO.pendingOrders(): List<String>` — Q6
  - `ReportDAO.revenueByCategory(): List<String>` — Q7
  - `ReportDAO.monthlyRevenue(): List<String>` — Q8
  - `ReportDAO.fullOrderDetails(int orderId): List<String>` — Q9
  - `ReportDAO.customersWithNoOrders(): List<String>` — Q10

- [ ] **Step 1: Write sql/queries.sql**

```sql
-- sql/queries.sql
-- 10 required analytical queries

-- Q1: All products with their category name
SELECT p.product_id, p.name AS product, c.name AS category, p.price, p.stock_qty
FROM product p
LEFT JOIN category c ON p.category_id = c.category_id
ORDER BY p.product_id;

-- Q2: All orders for a specific customer
SELECT o.order_id, o.order_date, o.status, o.total_amount
FROM "order" o
WHERE o.customer_id = :customer_id
ORDER BY o.order_date DESC;

-- Q3: Top 5 best-selling products by total quantity sold
SELECT p.product_id, p.name, SUM(oi.quantity) AS total_sold
FROM order_item oi
JOIN product p ON oi.product_id = p.product_id
GROUP BY p.product_id, p.name
ORDER BY total_sold DESC
LIMIT 5;

-- Q4: Customers who spent more than a given amount
SELECT c.customer_id, c.first_name, c.last_name, SUM(o.total_amount) AS total_spent
FROM customer c
JOIN "order" o ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.first_name, c.last_name
HAVING SUM(o.total_amount) > :min_amount
ORDER BY total_spent DESC;

-- Q5: Products with low stock (qty < 10)
SELECT product_id, name, stock_qty
FROM product
WHERE stock_qty < 10
ORDER BY stock_qty;

-- Q6: All orders with status = 'pending'
SELECT o.order_id, c.first_name, c.last_name, o.order_date, o.total_amount
FROM "order" o
JOIN customer c ON o.customer_id = c.customer_id
WHERE o.status = 'pending'
ORDER BY o.order_date;

-- Q7: Total revenue per category
SELECT c.name AS category, SUM(oi.unit_price * oi.quantity) AS revenue
FROM order_item oi
JOIN product p ON oi.product_id = p.product_id
JOIN category c ON p.category_id = c.category_id
GROUP BY c.name
ORDER BY revenue DESC;

-- Q8: Monthly revenue report
SELECT DATE_TRUNC('month', o.order_date) AS month, SUM(o.total_amount) AS revenue
FROM "order" o
GROUP BY DATE_TRUNC('month', o.order_date)
ORDER BY month DESC;

-- Q9: Full order details — customer + items + products
SELECT o.order_id, c.first_name, c.last_name,
       p.name AS product, oi.quantity, oi.unit_price,
       (oi.quantity * oi.unit_price) AS line_total,
       o.status, o.order_date
FROM "order" o
JOIN customer c ON o.customer_id = c.customer_id
JOIN order_item oi ON o.order_id = oi.order_id
JOIN product p ON oi.product_id = p.product_id
WHERE o.order_id = :order_id;

-- Q10: Customers who have never placed an order
SELECT c.customer_id, c.first_name, c.last_name, c.email
FROM customer c
LEFT JOIN "order" o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;
```

- [ ] **Step 2: Write ReportDAO.java**

```java
package com.smartstore.dao;

import com.smartstore.db.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    // Q1: All products with their category name
    public List<String> productsWithCategory() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT p.product_id, p.name AS product, c.name AS category, p.price, p.stock_qty " +
                     "FROM product p LEFT JOIN category c ON p.category_id = c.category_id ORDER BY p.product_id";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("[%d] %-30s | Cat: %-15s | $%-8s | Stock: %d",
                    rs.getInt("product_id"), rs.getString("product"),
                    rs.getString("category"), rs.getBigDecimal("price"), rs.getInt("stock_qty")));
            }
        }
        return rows;
    }

    // Q2: All orders for a specific customer
    public List<String> ordersForCustomer(int customerId) throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT order_id, order_date, status, total_amount FROM \"order\" " +
                     "WHERE customer_id = ? ORDER BY order_date DESC";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(String.format("[%d] %s | %-10s | $%s",
                        rs.getInt("order_id"), rs.getTimestamp("order_date"),
                        rs.getString("status"), rs.getBigDecimal("total_amount")));
                }
            }
        }
        return rows;
    }

    // Q3: Top 5 best-selling products
    public List<String> top5BestSelling() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT p.product_id, p.name, SUM(oi.quantity) AS total_sold " +
                     "FROM order_item oi JOIN product p ON oi.product_id = p.product_id " +
                     "GROUP BY p.product_id, p.name ORDER BY total_sold DESC LIMIT 5";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int rank = 1;
            while (rs.next()) {
                rows.add(String.format("#%d [%d] %-30s | Sold: %d",
                    rank++, rs.getInt("product_id"), rs.getString("name"), rs.getInt("total_sold")));
            }
        }
        return rows;
    }

    // Q4: High spenders
    public List<String> highSpenders(BigDecimal minAmount) throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.first_name, c.last_name, SUM(o.total_amount) AS total_spent " +
                     "FROM customer c JOIN \"order\" o ON c.customer_id = o.customer_id " +
                     "GROUP BY c.customer_id, c.first_name, c.last_name " +
                     "HAVING SUM(o.total_amount) > ? ORDER BY total_spent DESC";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setBigDecimal(1, minAmount);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(String.format("[%d] %s %s — $%s",
                        rs.getInt("customer_id"), rs.getString("first_name"),
                        rs.getString("last_name"), rs.getBigDecimal("total_spent")));
                }
            }
        }
        return rows;
    }

    // Q5: Low stock (< 10)
    public List<String> lowStockProducts() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT product_id, name, stock_qty FROM product WHERE stock_qty < 10 ORDER BY stock_qty";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("[%d] %-30s | Stock: %d",
                    rs.getInt("product_id"), rs.getString("name"), rs.getInt("stock_qty")));
            }
        }
        return rows;
    }

    // Q6: Pending orders
    public List<String> pendingOrders() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT o.order_id, c.first_name, c.last_name, o.order_date, o.total_amount " +
                     "FROM \"order\" o JOIN customer c ON o.customer_id = c.customer_id " +
                     "WHERE o.status = 'pending' ORDER BY o.order_date";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("[%d] %s %s | %s | $%s",
                    rs.getInt("order_id"), rs.getString("first_name"), rs.getString("last_name"),
                    rs.getTimestamp("order_date"), rs.getBigDecimal("total_amount")));
            }
        }
        return rows;
    }

    // Q7: Revenue by category
    public List<String> revenueByCategory() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT c.name AS category, SUM(oi.unit_price * oi.quantity) AS revenue " +
                     "FROM order_item oi JOIN product p ON oi.product_id = p.product_id " +
                     "JOIN category c ON p.category_id = c.category_id " +
                     "GROUP BY c.name ORDER BY revenue DESC";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("%-20s | $%s", rs.getString("category"), rs.getBigDecimal("revenue")));
            }
        }
        return rows;
    }

    // Q8: Monthly revenue
    public List<String> monthlyRevenue() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT DATE_TRUNC('month', o.order_date) AS month, SUM(o.total_amount) AS revenue " +
                     "FROM \"order\" o GROUP BY DATE_TRUNC('month', o.order_date) ORDER BY month DESC";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("%s | $%s",
                    rs.getTimestamp("month").toLocalDateTime().toLocalDate(),
                    rs.getBigDecimal("revenue")));
            }
        }
        return rows;
    }

    // Q9: Full order details
    public List<String> fullOrderDetails(int orderId) throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT o.order_id, c.first_name, c.last_name, p.name AS product, " +
                     "oi.quantity, oi.unit_price, (oi.quantity * oi.unit_price) AS line_total, " +
                     "o.status, o.order_date " +
                     "FROM \"order\" o JOIN customer c ON o.customer_id = c.customer_id " +
                     "JOIN order_item oi ON o.order_id = oi.order_id " +
                     "JOIN product p ON oi.product_id = p.product_id " +
                     "WHERE o.order_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (first) {
                        rows.add(String.format("Order #%d | %s %s | %s | %s",
                            rs.getInt("order_id"), rs.getString("first_name"), rs.getString("last_name"),
                            rs.getString("status"), rs.getTimestamp("order_date")));
                        first = false;
                    }
                    rows.add(String.format("  %-30s x%d @ $%s = $%s",
                        rs.getString("product"), rs.getInt("quantity"),
                        rs.getBigDecimal("unit_price"), rs.getBigDecimal("line_total")));
                }
            }
        }
        return rows;
    }

    // Q10: Customers with no orders
    public List<String> customersWithNoOrders() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.first_name, c.last_name, c.email " +
                     "FROM customer c LEFT JOIN \"order\" o ON c.customer_id = o.customer_id " +
                     "WHERE o.order_id IS NULL ORDER BY c.customer_id";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("[%d] %s %s <%s>",
                    rs.getInt("customer_id"), rs.getString("first_name"),
                    rs.getString("last_name"), rs.getString("email")));
            }
        }
        return rows;
    }
}
```

- [ ] **Step 3: Compile**

```bash
mvn compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 4: Commit**

```bash
git add sql/queries.sql src/main/java/com/smartstore/dao/ReportDAO.java
git commit -m "feat(dao): add ReportDAO with all 10 analytical queries + queries.sql"
```

---

## Task 10: UI Layer

**Files:**
- Create: `src/main/java/com/smartstore/ui/CustomerMenu.java`
- Create: `src/main/java/com/smartstore/ui/ProductMenu.java`
- Create: `src/main/java/com/smartstore/ui/OrderMenu.java`
- Create: `src/main/java/com/smartstore/ui/ReportMenu.java`
- Create: `src/main/java/com/smartstore/ui/MainMenu.java`

**Interfaces:**
- Consumes: `CustomerDAO`, `CategoryDAO`, `ProductDAO`, `OrderDAO`, `ReportDAO`
- Produces: all menus accept a `Scanner` in their constructor; each has a `show()` method that loops until user enters `0`

- [ ] **Step 1: Write CustomerMenu.java**

```java
package com.smartstore.ui;

import com.smartstore.dao.CustomerDAO;
import com.smartstore.model.Customer;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CustomerMenu {
    private final Scanner sc;
    private final CustomerDAO dao = new CustomerDAO();

    public CustomerMenu(Scanner sc) { this.sc = sc; }

    public void show() {
        while (true) {
            System.out.println("\n--- Customers ---");
            System.out.println("1. Add customer");
            System.out.println("2. Update customer");
            System.out.println("3. Delete customer");
            System.out.println("4. Search by ID");
            System.out.println("5. List all customers");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addCustomer();
                    case "2" -> updateCustomer();
                    case "3" -> deleteCustomer();
                    case "4" -> searchById();
                    case "5" -> listAll();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("DB error: " + e.getMessage());
            }
        }
    }

    private void addCustomer() throws SQLException {
        System.out.print("First name: "); String fn = sc.nextLine();
        System.out.print("Last name: ");  String ln = sc.nextLine();
        System.out.print("Email: ");      String em = sc.nextLine();
        System.out.print("Phone: ");      String ph = sc.nextLine();
        System.out.print("Street: ");     String st = sc.nextLine();
        System.out.print("City: ");       String ci = sc.nextLine();
        System.out.print("Country: ");    String co = sc.nextLine();
        int id = dao.insert(new Customer(0, fn, ln, em, ph, st, ci, co));
        System.out.println("Created customer #" + id);
    }

    private void updateCustomer() throws SQLException {
        System.out.print("Customer ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Customer> opt = dao.findById(id);
        if (opt.isEmpty()) { System.out.println("Not found."); return; }
        Customer c = opt.get();
        System.out.print("First name [" + c.getFirstName() + "]: "); String fn = sc.nextLine();
        System.out.print("Last name ["  + c.getLastName()  + "]: "); String ln = sc.nextLine();
        System.out.print("Email ["      + c.getEmail()     + "]: "); String em = sc.nextLine();
        System.out.print("Phone ["      + c.getPhone()     + "]: "); String ph = sc.nextLine();
        System.out.print("Street ["     + c.getStreet()    + "]: "); String st = sc.nextLine();
        System.out.print("City ["       + c.getCity()      + "]: "); String ci = sc.nextLine();
        System.out.print("Country ["    + c.getCountry()   + "]: "); String co = sc.nextLine();
        c.setFirstName(fn.isBlank() ? c.getFirstName() : fn);
        c.setLastName(ln.isBlank()  ? c.getLastName()  : ln);
        c.setEmail(em.isBlank()     ? c.getEmail()     : em);
        c.setPhone(ph.isBlank()     ? c.getPhone()     : ph);
        c.setStreet(st.isBlank()    ? c.getStreet()    : st);
        c.setCity(ci.isBlank()      ? c.getCity()      : ci);
        c.setCountry(co.isBlank()   ? c.getCountry()   : co);
        System.out.println(dao.update(c) ? "Updated." : "Update failed.");
    }

    private void deleteCustomer() throws SQLException {
        System.out.print("Customer ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(dao.delete(id) ? "Deleted." : "Not found.");
    }

    private void searchById() throws SQLException {
        System.out.print("Customer ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        dao.findById(id).ifPresentOrElse(System.out::println, () -> System.out.println("Not found."));
    }

    private void listAll() throws SQLException {
        List<Customer> list = dao.findAll();
        if (list.isEmpty()) { System.out.println("No customers."); return; }
        list.forEach(System.out::println);
    }
}
```

- [ ] **Step 2: Write ProductMenu.java**

```java
package com.smartstore.ui;

import com.smartstore.dao.CategoryDAO;
import com.smartstore.dao.ProductDAO;
import com.smartstore.model.Category;
import com.smartstore.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ProductMenu {
    private final Scanner sc;
    private final ProductDAO productDao = new ProductDAO();
    private final CategoryDAO categoryDao = new CategoryDAO();

    public ProductMenu(Scanner sc) { this.sc = sc; }

    public void show() {
        while (true) {
            System.out.println("\n--- Products ---");
            System.out.println("1. Add product");
            System.out.println("2. Update product");
            System.out.println("3. Delete product");
            System.out.println("4. Search by ID");
            System.out.println("5. List all products");
            System.out.println("6. Add category");
            System.out.println("7. List categories");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addProduct();
                    case "2" -> updateProduct();
                    case "3" -> deleteProduct();
                    case "4" -> searchById();
                    case "5" -> listAll();
                    case "6" -> addCategory();
                    case "7" -> listCategories();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addProduct() throws SQLException {
        listCategories();
        System.out.print("Name: ");          String name = sc.nextLine();
        System.out.print("Description: ");   String desc = sc.nextLine();
        System.out.print("Price: ");         BigDecimal price = new BigDecimal(sc.nextLine().trim());
        System.out.print("Stock qty: ");     int stock = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Category ID: ");   int catId = Integer.parseInt(sc.nextLine().trim());
        int id = productDao.insert(new Product(0, name, desc, price, stock, catId));
        System.out.println("Created product #" + id);
    }

    private void updateProduct() throws SQLException {
        System.out.print("Product ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Product> opt = productDao.findById(id);
        if (opt.isEmpty()) { System.out.println("Not found."); return; }
        Product p = opt.get();
        System.out.print("Name [" + p.getName() + "]: ");            String name = sc.nextLine();
        System.out.print("Description [" + p.getDescription() + "]: "); String desc = sc.nextLine();
        System.out.print("Price [" + p.getPrice() + "]: ");          String priceStr = sc.nextLine();
        System.out.print("Stock qty [" + p.getStockQty() + "]: ");   String stockStr = sc.nextLine();
        System.out.print("Category ID [" + p.getCategoryId() + "]: "); String catStr = sc.nextLine();
        p.setName(name.isBlank() ? p.getName() : name);
        p.setDescription(desc.isBlank() ? p.getDescription() : desc);
        if (!priceStr.isBlank()) p.setPrice(new BigDecimal(priceStr));
        if (!stockStr.isBlank()) p.setStockQty(Integer.parseInt(stockStr));
        if (!catStr.isBlank())   p.setCategoryId(Integer.parseInt(catStr));
        System.out.println(productDao.update(p) ? "Updated." : "Update failed.");
    }

    private void deleteProduct() throws SQLException {
        System.out.print("Product ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(productDao.delete(id) ? "Deleted." : "Not found.");
    }

    private void searchById() throws SQLException {
        System.out.print("Product ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        productDao.findById(id).ifPresentOrElse(System.out::println, () -> System.out.println("Not found."));
    }

    private void listAll() throws SQLException {
        List<Product> list = productDao.findAll();
        if (list.isEmpty()) { System.out.println("No products."); return; }
        list.forEach(System.out::println);
    }

    private void addCategory() throws SQLException {
        System.out.print("Category name: ");   String name = sc.nextLine();
        System.out.print("Description: ");     String desc = sc.nextLine();
        int id = categoryDao.insert(new Category(0, name, desc));
        System.out.println("Created category #" + id);
    }

    private void listCategories() throws SQLException {
        List<Category> list = categoryDao.findAll();
        if (list.isEmpty()) { System.out.println("No categories."); return; }
        list.forEach(System.out::println);
    }
}
```

- [ ] **Step 3: Write OrderMenu.java**

```java
package com.smartstore.ui;

import com.smartstore.dao.OrderDAO;
import com.smartstore.dao.ProductDAO;
import com.smartstore.model.Order;
import com.smartstore.model.OrderItem;
import com.smartstore.model.Product;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class OrderMenu {
    private final Scanner sc;
    private final OrderDAO orderDao = new OrderDAO();
    private final ProductDAO productDao = new ProductDAO();

    public OrderMenu(Scanner sc) { this.sc = sc; }

    public void show() {
        while (true) {
            System.out.println("\n--- Orders ---");
            System.out.println("1. Place new order");
            System.out.println("2. Update order status");
            System.out.println("3. View order details");
            System.out.println("4. Orders by customer");
            System.out.println("5. Pending orders");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> placeOrder();
                    case "2" -> updateStatus();
                    case "3" -> viewOrderDetails();
                    case "4" -> ordersByCustomer();
                    case "5" -> pendingOrders();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void placeOrder() throws SQLException {
        System.out.print("Customer ID: ");
        int customerId = Integer.parseInt(sc.nextLine().trim());
        List<OrderItem> items = new ArrayList<>();
        while (true) {
            System.out.print("Product ID (0 to finish): ");
            int productId = Integer.parseInt(sc.nextLine().trim());
            if (productId == 0) break;
            Optional<Product> p = productDao.findById(productId);
            if (p.isEmpty()) { System.out.println("Product not found, skipping."); continue; }
            System.out.println("  " + p.get());
            System.out.print("Quantity: ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            items.add(new OrderItem(0, 0, productId, qty, null));
        }
        if (items.isEmpty()) { System.out.println("No items — order cancelled."); return; }
        int orderId = orderDao.placeOrder(customerId, items);
        System.out.println("Order #" + orderId + " placed successfully.");
    }

    private void updateStatus() throws SQLException {
        System.out.print("Order ID: ");
        int orderId = Integer.parseInt(sc.nextLine().trim());
        System.out.println("Statuses: pending, processing, shipped, delivered, cancelled");
        System.out.print("New status: ");
        String status = sc.nextLine().trim();
        System.out.println(orderDao.updateStatus(orderId, status) ? "Status updated." : "Order not found.");
    }

    private void viewOrderDetails() throws SQLException {
        System.out.print("Order ID: ");
        int orderId = Integer.parseInt(sc.nextLine().trim());
        Optional<Order> opt = orderDao.findById(orderId);
        if (opt.isEmpty()) { System.out.println("Order not found."); return; }
        System.out.println(opt.get());
        orderDao.getOrderItems(orderId).forEach(System.out::println);
    }

    private void ordersByCustomer() throws SQLException {
        System.out.print("Customer ID: ");
        int customerId = Integer.parseInt(sc.nextLine().trim());
        List<Order> orders = orderDao.findByCustomer(customerId);
        if (orders.isEmpty()) { System.out.println("No orders found."); return; }
        orders.forEach(System.out::println);
    }

    private void pendingOrders() throws SQLException {
        List<Order> orders = orderDao.findByStatus("pending");
        if (orders.isEmpty()) { System.out.println("No pending orders."); return; }
        orders.forEach(System.out::println);
    }
}
```

- [ ] **Step 4: Write ReportMenu.java**

```java
package com.smartstore.ui;

import com.smartstore.dao.ReportDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ReportMenu {
    private final Scanner sc;
    private final ReportDAO dao = new ReportDAO();

    public ReportMenu(Scanner sc) { this.sc = sc; }

    public void show() {
        while (true) {
            System.out.println("\n--- Reports ---");
            System.out.println("1.  Products with category");
            System.out.println("2.  Orders for a customer");
            System.out.println("3.  Top 5 best-selling products");
            System.out.println("4.  High spenders");
            System.out.println("5.  Low stock products (< 10)");
            System.out.println("6.  Pending orders");
            System.out.println("7.  Revenue by category");
            System.out.println("8.  Monthly revenue");
            System.out.println("9.  Full order details");
            System.out.println("10. Customers with no orders");
            System.out.println("0.  Back");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1"  -> print(dao.productsWithCategory());
                    case "2"  -> { System.out.print("Customer ID: ");
                                   print(dao.ordersForCustomer(Integer.parseInt(sc.nextLine().trim()))); }
                    case "3"  -> print(dao.top5BestSelling());
                    case "4"  -> { System.out.print("Minimum spend: $");
                                   print(dao.highSpenders(new BigDecimal(sc.nextLine().trim()))); }
                    case "5"  -> print(dao.lowStockProducts());
                    case "6"  -> print(dao.pendingOrders());
                    case "7"  -> print(dao.revenueByCategory());
                    case "8"  -> print(dao.monthlyRevenue());
                    case "9"  -> { System.out.print("Order ID: ");
                                   print(dao.fullOrderDetails(Integer.parseInt(sc.nextLine().trim()))); }
                    case "10" -> print(dao.customersWithNoOrders());
                    case "0"  -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void print(List<String> rows) {
        if (rows.isEmpty()) { System.out.println("No results."); return; }
        rows.forEach(System.out::println);
    }
}
```

- [ ] **Step 5: Write MainMenu.java**

```java
package com.smartstore.ui;

import java.util.Scanner;

public class MainMenu {
    private final Scanner sc;

    public MainMenu(Scanner sc) { this.sc = sc; }

    public void run() {
        while (true) {
            System.out.println("\n========= SmartStore =========");
            System.out.println("1. Customers");
            System.out.println("2. Products");
            System.out.println("3. Orders");
            System.out.println("4. Reports");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> new CustomerMenu(sc).show();
                case "2" -> new ProductMenu(sc).show();
                case "3" -> new OrderMenu(sc).show();
                case "4" -> new ReportMenu(sc).show();
                case "0" -> { System.out.println("Goodbye."); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
```

- [ ] **Step 6: Compile**

```bash
mvn compile
```
Expected: `BUILD SUCCESS`

- [ ] **Step 7: Commit**

```bash
git add src/main/java/com/smartstore/ui/
git commit -m "feat(ui): add all terminal menus (Customer, Product, Order, Report, Main)"
```

---

## Task 11: Main Entry Point + Full Test Run

**Files:**
- Create: `src/main/java/com/smartstore/Main.java`

**Interfaces:**
- Consumes: `MainMenu`, `DatabaseConnection`
- Produces: runnable JAR via `mvn package && java -jar target/smartstore-1.0.0.jar`

- [ ] **Step 1: Write Main.java**

```java
package com.smartstore;

import com.smartstore.db.DatabaseConnection;
import com.smartstore.ui.MainMenu;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            new MainMenu(sc).run();
        } finally {
            try {
                DatabaseConnection.close();
            } catch (SQLException e) {
                System.err.println("Error closing DB: " + e.getMessage());
            }
        }
    }
}
```

- [ ] **Step 2: Run all tests**

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore_test \
  mvn test
```
Expected: `Tests run: 14, Failures: 0, Errors: 0` (7 CustomerDAO + 7 ProductDAO)

- [ ] **Step 3: Build fat JAR**

```bash
mvn package -DskipTests
```
Expected: `BUILD SUCCESS`, fat JAR at `target/smartstore-1.0.0.jar`

- [ ] **Step 4: Smoke test — launch the app**

```bash
DB_URL=jdbc:postgresql://localhost:5432/smartstore \
  java -jar target/smartstore-1.0.0.jar
```
Expected: SmartStore main menu appears. Navigate: `1 → 1` (add a customer), then `0 → 0` to exit.

- [ ] **Step 5: Final commit**

```bash
git add src/main/java/com/smartstore/Main.java
git commit -m "feat: wire Main entry point — SmartStore complete"
```

---

## Self-Review Checklist

### Spec Coverage

| Requirement | Task |
|-------------|------|
| 5 tables with correct columns | Task 2 |
| `unit_price` price snapshot | Task 8 (`placeOrder`) |
| Stock trigger | Task 2 |
| 3NF compliance | Task 2 (schema comments) |
| CustomerDAO CRUD + tests | Task 5 |
| ProductDAO CRUD + low-stock + tests | Task 7 |
| CategoryDAO | Task 6 |
| OrderDAO (place, status, items) | Task 8 |
| 10 analytical SQL queries | Task 9 |
| Customer menu | Task 10 |
| Product menu | Task 10 |
| Order menu | Task 10 |
| Reports menu | Task 10 |
| Main menu | Task 10 |
| JUnit 5, real DB, no mocks | Tasks 5, 7 |
| Maven fat JAR | Task 1, 11 |
| No SQL in UI layer | All UI tasks |
| No print in DAO layer | All DAO tasks |

All 10 queries ✅ — each maps to a `ReportDAO` method and a `ReportMenu` option.

### Placeholder Scan

No TBDs, TODOs, or "similar to task N" references found. All steps contain actual code.

### Type Consistency

- `CustomerDAO.insert(Customer): int` — used in `CustomerMenu.addCustomer()` ✅
- `ProductDAO.findLowStock(int): List<Product>` — used in `ProductDAOTest` ✅
- `OrderDAO.placeOrder(int, List<OrderItem>): int` — used in `OrderMenu.placeOrder()` ✅
- `ReportDAO` methods return `List<String>` — consumed by `ReportMenu.print()` ✅
