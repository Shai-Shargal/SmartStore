package com.smartstore.ui;

import com.smartstore.dao.CategoryDAO;
import com.smartstore.dao.ProductDAO;
import com.smartstore.model.Category;
import com.smartstore.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ProductMenu {
    private final Scanner sc;
    private final ProductDAO productDao = new ProductDAO();
    private final CategoryDAO categoryDao = new CategoryDAO();

    public ProductMenu(Scanner sc) { this.sc = sc; }

    public void show() {
        while (true) {
            System.out.println("\n--- Products ---");
            System.out.println("1. Add product");
            System.out.println("2. Update product");
            System.out.println("3. Delete product");
            System.out.println("4. Search by ID");
            System.out.println("5. List all products");
            System.out.println("6. Add category");
            System.out.println("7. List categories");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addProduct();
                    case "2" -> updateProduct();
                    case "3" -> deleteProduct();
                    case "4" -> searchById();
                    case "5" -> listAll();
                    case "6" -> addCategory();
                    case "7" -> listCategories();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void addProduct() throws SQLException {
        listCategories();
        System.out.print("Name: ");          String name = sc.nextLine();
        System.out.print("Description: ");   String desc = sc.nextLine();
        System.out.print("Price: ");         BigDecimal price = new BigDecimal(sc.nextLine().trim());
        System.out.print("Stock qty: ");     int stock = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Category ID: ");   int catId = Integer.parseInt(sc.nextLine().trim());
        int id = productDao.insert(new Product(0, name, desc, price, stock, catId));
        System.out.println("Created product #" + id);
    }

    private void updateProduct() throws SQLException {
        System.out.print("Product ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Product> opt = productDao.findById(id);
        if (opt.isEmpty()) { System.out.println("Not found."); return; }
        Product p = opt.get();
        System.out.print("Name [" + p.getName() + "]: ");               String name = sc.nextLine();
        System.out.print("Description [" + p.getDescription() + "]: "); String desc = sc.nextLine();
        System.out.print("Price [" + p.getPrice() + "]: ");             String priceStr = sc.nextLine();
        System.out.print("Stock qty [" + p.getStockQty() + "]: ");      String stockStr = sc.nextLine();
        System.out.print("Category ID [" + p.getCategoryId() + "]: ");  String catStr = sc.nextLine();
        p.setName(name.isBlank() ? p.getName() : name);
        p.setDescription(desc.isBlank() ? p.getDescription() : desc);
        if (!priceStr.isBlank()) p.setPrice(new BigDecimal(priceStr));
        if (!stockStr.isBlank()) p.setStockQty(Integer.parseInt(stockStr));
        if (!catStr.isBlank())   p.setCategoryId(Integer.parseInt(catStr));
        System.out.println(productDao.update(p) ? "Updated." : "Update failed.");
    }

    private void deleteProduct() throws SQLException {
        System.out.print("Product ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(productDao.delete(id) ? "Deleted." : "Not found.");
    }

    private void searchById() throws SQLException {
        System.out.print("Product ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        productDao.findById(id).ifPresentOrElse(System.out::println, () -> System.out.println("Not found."));
    }

    private void listAll() throws SQLException {
        List<Product> list = productDao.findAll();
        if (list.isEmpty()) { System.out.println("No products."); return; }
        list.forEach(System.out::println);
    }

    private void addCategory() throws SQLException {
        System.out.print("Category name: "); String name = sc.nextLine();
        System.out.print("Description: ");   String desc = sc.nextLine();
        int id = categoryDao.insert(new Category(0, name, desc));
        System.out.println("Created category #" + id);
    }

    private void listCategories() throws SQLException {
        List<Category> list = categoryDao.findAll();
        if (list.isEmpty()) { System.out.println("No categories."); return; }
        list.forEach(System.out::println);
    }
}
