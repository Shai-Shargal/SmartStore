package com.smartstore;

import com.smartstore.db.DatabaseConnection;
import com.smartstore.ui.Dashboard;
import com.smartstore.ui.MainMenu;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Dashboard.show();
        try (Scanner sc = new Scanner(System.in)) {
            new MainMenu(sc).run();
        } finally {
            try {
                DatabaseConnection.close();
            } catch (SQLException e) {
                System.err.println("Error closing DB: " + e.getMessage());
            }
        }
    }
}
