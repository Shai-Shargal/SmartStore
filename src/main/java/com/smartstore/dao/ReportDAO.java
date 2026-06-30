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
                Timestamp ts = rs.getTimestamp("month");
                rows.add(String.format("%s | $%s",
                    ts != null ? ts.toLocalDateTime().toLocalDate() : "unknown",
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

    // V1: Order summary via vw_order_summary
    public List<String> orderSummary() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT order_id, customer_name, status, total_amount, item_count, order_date " +
                     "FROM vw_order_summary ORDER BY order_date DESC";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("[#%d] %-20s | %-10s | $%-10s | %d items | %s",
                    rs.getInt("order_id"), rs.getString("customer_name"),
                    rs.getString("status"), rs.getBigDecimal("total_amount"),
                    rs.getInt("item_count"), rs.getTimestamp("order_date")));
            }
        }
        return rows;
    }

    // V2: Customer stats via vw_customer_stats
    public List<String> customerStats() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT customer_name, email, city, total_orders, total_spent " +
                     "FROM vw_customer_stats ORDER BY total_spent DESC";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(String.format("%-22s | %-25s | %-12s | %d orders | $%s",
                    rs.getString("customer_name"), rs.getString("email"),
                    rs.getString("city"), rs.getInt("total_orders"),
                    rs.getBigDecimal("total_spent")));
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
