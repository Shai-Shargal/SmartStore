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
