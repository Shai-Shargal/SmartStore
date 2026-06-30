package com.smartstore.dao;

import com.smartstore.db.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DashboardDAO {

    public long totalCustomers() throws SQLException {
        return scalar("SELECT COUNT(*) FROM customer");
    }

    public long totalProducts() throws SQLException {
        return scalar("SELECT COUNT(*) FROM product");
    }

    public long ordersToday() throws SQLException {
        return scalar("SELECT COUNT(*) FROM \"order\" WHERE DATE(order_date) = CURRENT_DATE");
    }

    public BigDecimal totalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM \"order\" WHERE status != 'cancelled'";
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    private long scalar(String sql) throws SQLException {
        try (Statement st = DatabaseConnection.getInstance().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
