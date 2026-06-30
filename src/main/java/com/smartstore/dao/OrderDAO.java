package com.smartstore.dao;

import com.smartstore.db.DatabaseConnection;
import com.smartstore.model.Order;
import com.smartstore.model.OrderItem;
import java.math.BigDecimal;
import java.sql.*;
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
                    if (!rs.next()) throw new SQLException("INSERT into \"order\" returned no generated ID");
                    orderId = rs.getInt(1);
                }
            }

            // Fetch current product price as unit_price snapshot
            BigDecimal total = BigDecimal.ZERO;
            String priceSql = "SELECT price, stock_qty FROM product WHERE product_id = ? FOR UPDATE";
            String itemSql = "INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
            for (OrderItem item : items) {
                BigDecimal unitPrice;
                try (PreparedStatement ps = conn.prepareStatement(priceSql)) {
                    ps.setInt(1, item.getProductId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Product not found: " + item.getProductId());
                        int availableStock = rs.getInt("stock_qty");
                        if (availableStock < item.getQuantity()) {
                            throw new SQLException("Insufficient stock for product #" + item.getProductId() +
                                ": requested " + item.getQuantity() + ", available " + availableStock);
                        }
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
