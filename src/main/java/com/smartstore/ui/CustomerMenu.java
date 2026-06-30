package com.smartstore.ui;

import com.smartstore.dao.CustomerDAO;
import com.smartstore.model.Customer;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class CustomerMenu {
    private final Scanner sc;
    private final CustomerDAO dao = new CustomerDAO();

    public CustomerMenu(Scanner sc) { this.sc = sc; }

    public void show() {
        String H = Ansi.CYAN + Ansi.BOLD;
        String R = Ansi.RESET;
        while (true) {
            System.out.println("\n" + H + "--- Customers ---" + R);
            System.out.println("1. Add customer");
            System.out.println("2. Update customer");
            System.out.println("3. Delete customer");
            System.out.println("4. Search by ID");
            System.out.println("5. List all customers");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addCustomer();
                    case "2" -> updateCustomer();
                    case "3" -> deleteCustomer();
                    case "4" -> searchById();
                    case "5" -> listAll();
                    case "0" -> { return; }
                    default  -> System.out.println(Ansi.RED + "Invalid choice." + R);
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println(Ansi.RED + "Error: " + e.getMessage() + R);
            }
        }
    }

    private void addCustomer() throws SQLException {
        System.out.print("First name: "); String fn = sc.nextLine();
        System.out.print("Last name: ");  String ln = sc.nextLine();
        System.out.print("Email: ");      String em = sc.nextLine();
        System.out.print("Phone: ");      String ph = sc.nextLine();
        System.out.print("Street: ");     String st = sc.nextLine();
        System.out.print("City: ");       String ci = sc.nextLine();
        System.out.print("Country: ");    String co = sc.nextLine();
        int id = dao.insert(new Customer(0, fn, ln, em, ph, st, ci, co));
        System.out.println(Ansi.GREEN + "Created customer #" + id + Ansi.RESET);
    }

    private void updateCustomer() throws SQLException {
        System.out.print("Customer ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Customer> opt = dao.findById(id);
        if (opt.isEmpty()) { System.out.println(Ansi.YELLOW + "Not found." + Ansi.RESET); return; }
        Customer c = opt.get();
        String H = Ansi.CYAN + Ansi.BOLD;
        String R = Ansi.RESET;
        while (true) {
            System.out.println("\n" + H + "-- Edit Customer #" + c.getCustomerId() + " --" + R);
            System.out.println("1. First name  [" + c.getFirstName() + "]");
            System.out.println("2. Last name   [" + c.getLastName()  + "]");
            System.out.println("3. Email       [" + c.getEmail()     + "]");
            System.out.println("4. Phone       [" + c.getPhone()     + "]");
            System.out.println("5. Street      [" + c.getStreet()    + "]");
            System.out.println("6. City        [" + c.getCity()      + "]");
            System.out.println("7. Country     [" + c.getCountry()   + "]");
            System.out.println("0. Save & back");
            System.out.print("Field to edit: ");
            String field = sc.nextLine().trim();
            switch (field) {
                case "1" -> { System.out.print("First name: ");  c.setFirstName(sc.nextLine()); }
                case "2" -> { System.out.print("Last name: ");   c.setLastName(sc.nextLine()); }
                case "3" -> { System.out.print("Email: ");       c.setEmail(sc.nextLine()); }
                case "4" -> { System.out.print("Phone: ");       c.setPhone(sc.nextLine()); }
                case "5" -> { System.out.print("Street: ");      c.setStreet(sc.nextLine()); }
                case "6" -> { System.out.print("City: ");        c.setCity(sc.nextLine()); }
                case "7" -> { System.out.print("Country: ");     c.setCountry(sc.nextLine()); }
                case "0" -> {
                    System.out.println(dao.update(c)
                        ? Ansi.GREEN + "Saved." + R
                        : Ansi.RED   + "Update failed." + R);
                    return;
                }
                default -> System.out.println(Ansi.RED + "Invalid choice." + R);
            }
        }
    }

    private void deleteCustomer() throws SQLException {
        System.out.print("Customer ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(dao.delete(id)
            ? Ansi.GREEN  + "Deleted."   + Ansi.RESET
            : Ansi.YELLOW + "Not found." + Ansi.RESET);
    }

    private void searchById() throws SQLException {
        System.out.print("Customer ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        dao.findById(id).ifPresentOrElse(
            c -> System.out.println(Ansi.GREEN + c + Ansi.RESET),
            ()  -> System.out.println(Ansi.YELLOW + "Not found." + Ansi.RESET));
    }

    private void listAll() throws SQLException {
        List<Customer> list = dao.findAll();
        if (list.isEmpty()) { System.out.println(Ansi.YELLOW + "No customers." + Ansi.RESET); return; }
        list.forEach(c -> System.out.println(Ansi.GREEN + c + Ansi.RESET));
    }
}
