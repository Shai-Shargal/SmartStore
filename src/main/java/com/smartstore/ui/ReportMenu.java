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
        String H = Ansi.CYAN + Ansi.BOLD;
        String R = Ansi.RESET;
        while (true) {
            System.out.println("\n" + H + "--- Reports ---" + R);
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
                    case "5"  -> printWarning(dao.lowStockProducts());
                    case "6"  -> printWarning(dao.pendingOrders());
                    case "7"  -> print(dao.revenueByCategory());
                    case "8"  -> print(dao.monthlyRevenue());
                    case "9"  -> { System.out.print("Order ID: ");
                                   print(dao.fullOrderDetails(Integer.parseInt(sc.nextLine().trim()))); }
                    case "10" -> printWarning(dao.customersWithNoOrders());
                    case "0"  -> { return; }
                    default   -> System.out.println(Ansi.RED + "Invalid choice." + R);
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println(Ansi.RED + "Error: " + e.getMessage() + R);
            }
        }
    }

    private void print(List<String> rows) {
        if (rows.isEmpty()) { System.out.println(Ansi.YELLOW + "No results." + Ansi.RESET); return; }
        rows.forEach(r -> System.out.println(Ansi.GREEN + r + Ansi.RESET));
    }

    private void printWarning(List<String> rows) {
        if (rows.isEmpty()) { System.out.println(Ansi.YELLOW + "No results." + Ansi.RESET); return; }
        rows.forEach(r -> System.out.println(Ansi.YELLOW + r + Ansi.RESET));
    }
}
