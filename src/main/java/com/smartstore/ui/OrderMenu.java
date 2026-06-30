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
        String H = Ansi.CYAN + Ansi.BOLD;
        String R = Ansi.RESET;
        while (true) {
            System.out.println("\n" + H + "--- Orders ---" + R);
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
                    default  -> System.out.println(Ansi.RED + "Invalid choice." + R);
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println(Ansi.RED + "Error: " + e.getMessage() + R);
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
            if (p.isEmpty()) { System.out.println(Ansi.YELLOW + "Product not found, skipping." + Ansi.RESET); continue; }
            System.out.println("  " + Ansi.CYAN + p.get() + Ansi.RESET);
            System.out.print("Quantity: ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            items.add(new OrderItem(0, 0, productId, qty, null));
        }
        if (items.isEmpty()) { System.out.println(Ansi.YELLOW + "No items — order cancelled." + Ansi.RESET); return; }
        int orderId = orderDao.placeOrder(customerId, items);
        System.out.println(Ansi.GREEN + Ansi.BOLD + "Order #" + orderId + " placed successfully." + Ansi.RESET);
    }

    private void updateStatus() throws SQLException {
        System.out.print("Order ID: ");
        int orderId = Integer.parseInt(sc.nextLine().trim());
        System.out.println(Ansi.CYAN + "Statuses: pending, processing, shipped, delivered, cancelled" + Ansi.RESET);
        System.out.print("New status: ");
        String status = sc.nextLine().trim();
        System.out.println(orderDao.updateStatus(orderId, status)
            ? Ansi.GREEN  + "Status updated." + Ansi.RESET
            : Ansi.YELLOW + "Order not found." + Ansi.RESET);
    }

    private void viewOrderDetails() throws SQLException {
        System.out.print("Order ID: ");
        int orderId = Integer.parseInt(sc.nextLine().trim());
        Optional<Order> opt = orderDao.findById(orderId);
        if (opt.isEmpty()) { System.out.println(Ansi.YELLOW + "Order not found." + Ansi.RESET); return; }
        System.out.println(Ansi.BOLD + opt.get() + Ansi.RESET);
        orderDao.getOrderItems(orderId).forEach(i -> System.out.println(Ansi.GREEN + i + Ansi.RESET));
    }

    private void ordersByCustomer() throws SQLException {
        System.out.print("Customer ID: ");
        int customerId = Integer.parseInt(sc.nextLine().trim());
        List<Order> orders = orderDao.findByCustomer(customerId);
        if (orders.isEmpty()) { System.out.println(Ansi.YELLOW + "No orders found." + Ansi.RESET); return; }
        orders.forEach(o -> System.out.println(Ansi.BOLD + o + Ansi.RESET));
    }

    private void pendingOrders() throws SQLException {
        List<Order> orders = orderDao.findByStatus("pending");
        if (orders.isEmpty()) { System.out.println(Ansi.YELLOW + "No pending orders." + Ansi.RESET); return; }
        orders.forEach(o -> System.out.println(Ansi.YELLOW + o + Ansi.RESET));
    }
}
