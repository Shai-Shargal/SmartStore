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
