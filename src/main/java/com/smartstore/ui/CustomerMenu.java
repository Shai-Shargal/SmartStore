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
        while (true) {
            System.out.println("\n--- Customers ---");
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
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println("Error: " + e.getMessage());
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
        System.out.println("Created customer #" + id);
    }

    private void updateCustomer() throws SQLException {
        System.out.print("Customer ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Customer> opt = dao.findById(id);
        if (opt.isEmpty()) { System.out.println("Not found."); return; }
        Customer c = opt.get();
        System.out.print("First name [" + c.getFirstName() + "]: "); String fn = sc.nextLine();
        System.out.print("Last name ["  + c.getLastName()  + "]: "); String ln = sc.nextLine();
        System.out.print("Email ["      + c.getEmail()     + "]: "); String em = sc.nextLine();
        System.out.print("Phone ["      + c.getPhone()     + "]: "); String ph = sc.nextLine();
        System.out.print("Street ["     + c.getStreet()    + "]: "); String st = sc.nextLine();
        System.out.print("City ["       + c.getCity()      + "]: "); String ci = sc.nextLine();
        System.out.print("Country ["    + c.getCountry()   + "]: "); String co = sc.nextLine();
        c.setFirstName(fn.isBlank() ? c.getFirstName() : fn);
        c.setLastName(ln.isBlank()  ? c.getLastName()  : ln);
        c.setEmail(em.isBlank()     ? c.getEmail()     : em);
        c.setPhone(ph.isBlank()     ? c.getPhone()     : ph);
        c.setStreet(st.isBlank()    ? c.getStreet()    : st);
        c.setCity(ci.isBlank()      ? c.getCity()      : ci);
        c.setCountry(co.isBlank()   ? c.getCountry()   : co);
        System.out.println(dao.update(c) ? "Updated." : "Update failed.");
    }

    private void deleteCustomer() throws SQLException {
        System.out.print("Customer ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(dao.delete(id) ? "Deleted." : "Not found.");
    }

    private void searchById() throws SQLException {
        System.out.print("Customer ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        dao.findById(id).ifPresentOrElse(System.out::println, () -> System.out.println("Not found."));
    }

    private void listAll() throws SQLException {
        List<Customer> list = dao.findAll();
        if (list.isEmpty()) { System.out.println("No customers."); return; }
        list.forEach(System.out::println);
    }
}
