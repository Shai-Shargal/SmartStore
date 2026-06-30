package com.smartstore.ui;

import com.smartstore.dao.ReportDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ReportMenu {
    private final Scanner sc;
    private final ReportDAO dao = new ReportDAO();
    private String lastReportName;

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
            System.out.println(Ansi.CYAN + "--- Views ---" + Ansi.RESET);
            System.out.println("11. Order summary (vw_order_summary)");
            System.out.println("12. Customer stats (vw_customer_stats)");
            System.out.println("0.  Back");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1"  -> { lastReportName = "products_with_category";    print(dao.productsWithCategory()); }
                    case "2"  -> { System.out.print("Customer ID: ");
                                   lastReportName = "orders_for_customer";
                                   print(dao.ordersForCustomer(Integer.parseInt(sc.nextLine().trim()))); }
                    case "3"  -> { lastReportName = "top5_best_selling";         print(dao.top5BestSelling()); }
                    case "4"  -> { System.out.print("Minimum spend: $");
                                   lastReportName = "high_spenders";
                                   print(dao.highSpenders(new BigDecimal(sc.nextLine().trim()))); }
                    case "5"  -> { lastReportName = "low_stock";                 printWarning(dao.lowStockProducts()); }
                    case "6"  -> { lastReportName = "pending_orders";            printWarning(dao.pendingOrders()); }
                    case "7"  -> { lastReportName = "revenue_by_category";       print(dao.revenueByCategory()); }
                    case "8"  -> { lastReportName = "monthly_revenue";           print(dao.monthlyRevenue()); }
                    case "9"  -> { System.out.print("Order ID: ");
                                   lastReportName = "order_details";
                                   print(dao.fullOrderDetails(Integer.parseInt(sc.nextLine().trim()))); }
                    case "10" -> { lastReportName = "customers_no_orders";       printWarning(dao.customersWithNoOrders()); }
                    case "11" -> { lastReportName = "order_summary";             print(dao.orderSummary()); }
                    case "12" -> { lastReportName = "customer_stats";            print(dao.customerStats()); }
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
        offerExport(rows);
    }

    private void printWarning(List<String> rows) {
        if (rows.isEmpty()) { System.out.println(Ansi.YELLOW + "No results." + Ansi.RESET); return; }
        rows.forEach(r -> System.out.println(Ansi.YELLOW + r + Ansi.RESET));
        offerExport(rows);
    }

    private void offerExport(List<String> rows) {
        System.out.print(Ansi.CYAN + "Export to CSV? (y/n): " + Ansi.RESET);
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            CsvExporter.export(lastReportName, rows);
        }
    }
}
