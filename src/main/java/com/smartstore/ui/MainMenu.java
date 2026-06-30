package com.smartstore.ui;

import java.util.Scanner;

public class MainMenu {
    private final Scanner sc;

    public MainMenu(Scanner sc) { this.sc = sc; }

    public void run() {
        String H = Ansi.CYAN + Ansi.BOLD;
        String R = Ansi.RESET;
        while (true) {
            System.out.println("\n" + H + "========= SmartStore =========" + R);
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
                case "0" -> { System.out.println(H + "Goodbye." + R); return; }
                default  -> System.out.println(Ansi.RED + "Invalid choice." + R);
            }
        }
    }
}
