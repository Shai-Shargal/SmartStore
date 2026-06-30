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
        Connection c = DatabaseConnection.getInstance();
        try (Statement s = c.createStatement()) {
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

    @AfterAll
    static void tearDown() throws SQLException {
        try (Statement s = DatabaseConnection.getInstance().createStatement()) {
            s.execute("DELETE FROM customer WHERE email LIKE '%@test.com'");
        }
    }
}
