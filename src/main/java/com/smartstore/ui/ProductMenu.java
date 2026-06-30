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
        String H = Ansi.CYAN + Ansi.BOLD;
        String R = Ansi.RESET;
        while (true) {
            System.out.println("\n" + H + "--- Products ---" + R);
            System.out.println("1. Add product");
            System.out.println("2. Update product");
            System.out.println("3. Delete product");
            System.out.println("4. Search by ID");
            System.out.println("5. List all products");
            System.out.println("6. Add category");
            System.out.println("7. List categories");
            System.out.println("8. Search by name");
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
                    case "8" -> searchByName();
                    case "0" -> { return; }
                    default  -> System.out.println(Ansi.RED + "Invalid choice." + R);
                }
            } catch (SQLException | NumberFormatException e) {
                System.out.println(Ansi.RED + "Error: " + e.getMessage() + R);
            }
        }
    }

    private void addProduct() throws SQLException {
        listCategories();
        System.out.print("Name: ");        String name = sc.nextLine();
        System.out.print("Description: "); String desc = sc.nextLine();
        System.out.print("Price: ");       BigDecimal price = new BigDecimal(sc.nextLine().trim());
        System.out.print("Stock qty: ");   int stock = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Category ID: "); int catId = Integer.parseInt(sc.nextLine().trim());
        int id = productDao.insert(new Product(0, name, desc, price, stock, catId));
        System.out.println(Ansi.GREEN + "Created product #" + id + Ansi.RESET);
    }

    private void updateProduct() throws SQLException {
        System.out.print("Product ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Optional<Product> opt = productDao.findById(id);
        if (opt.isEmpty()) { System.out.println(Ansi.YELLOW + "Not found." + Ansi.RESET); return; }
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
        System.out.println(productDao.update(p)
            ? Ansi.GREEN  + "Updated."       + Ansi.RESET
            : Ansi.RED    + "Update failed." + Ansi.RESET);
    }

    private void deleteProduct() throws SQLException {
        System.out.print("Product ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.println(productDao.delete(id)
            ? Ansi.GREEN  + "Deleted."   + Ansi.RESET
            : Ansi.YELLOW + "Not found." + Ansi.RESET);
    }

    private void searchById() throws SQLException {
        System.out.print("Product ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        productDao.findById(id).ifPresentOrElse(
            p -> System.out.println(colorProduct(p)),
            ()  -> System.out.println(Ansi.YELLOW + "Not found." + Ansi.RESET));
    }

    private void listAll() throws SQLException {
        List<Product> list = productDao.findAll();
        if (list.isEmpty()) { System.out.println(Ansi.YELLOW + "No products." + Ansi.RESET); return; }
        list.forEach(p -> System.out.println(colorProduct(p)));
    }

    private void searchByName() throws SQLException {
        System.out.print("Search keyword: ");
        String keyword = sc.nextLine().trim();
        List<Product> list = productDao.findByName(keyword);
        if (list.isEmpty()) { System.out.println(Ansi.YELLOW + "No products found." + Ansi.RESET); return; }
        list.forEach(p -> System.out.println(colorProduct(p)));
    }

    private void addCategory() throws SQLException {
        System.out.print("Category name: "); String name = sc.nextLine();
        System.out.print("Description: ");   String desc = sc.nextLine();
        int id = categoryDao.insert(new Category(0, name, desc));
        System.out.println(Ansi.GREEN + "Created category #" + id + Ansi.RESET);
    }

    private void listCategories() throws SQLException {
        List<Category> list = categoryDao.findAll();
        if (list.isEmpty()) { System.out.println(Ansi.YELLOW + "No categories." + Ansi.RESET); return; }
        list.forEach(c -> System.out.println(Ansi.CYAN + c + Ansi.RESET));
    }

    private String colorProduct(Product p) {
        String stock = p.getStockQty() < 10
            ? Ansi.YELLOW + "Stock: " + p.getStockQty() + Ansi.RESET
            : "Stock: " + p.getStockQty();
        return String.format("[%d] %s | " + Ansi.GREEN + "$%s" + Ansi.RESET + " | %s | Cat: %d",
            p.getProductId(), p.getName(), p.getPrice(), stock, p.getCategoryId());
    }
}
