package com.smartstore.ui;

import com.smartstore.dao.DashboardDAO;
import java.math.BigDecimal;
import java.sql.SQLException;

public class Dashboard {

    public static void show() {
        String C = Ansi.CYAN + Ansi.BOLD;
        String G = Ansi.GREEN + Ansi.BOLD;
        String R = Ansi.RESET;

        System.out.println();
        System.out.println(C + "  ╔══════════════════════════════════╗" + R);
        System.out.println(C + "  ║       SmartStore Dashboard       ║" + R);
        System.out.println(C + "  ╠══════════════════════════════════╣" + R);

        try {
            DashboardDAO dao = new DashboardDAO();
            long customers = dao.totalCustomers();
            long products  = dao.totalProducts();
            long today     = dao.ordersToday();
            BigDecimal rev = dao.totalRevenue();

            System.out.printf(C + "  ║" + R + "  Customers       " + G + "%-16d" + R + C + "║" + R + "%n", customers);
            System.out.printf(C + "  ║" + R + "  Products        " + G + "%-16d" + R + C + "║" + R + "%n", products);
            System.out.printf(C + "  ║" + R + "  Orders today    " + G + "%-16d" + R + C + "║" + R + "%n", today);
            System.out.printf(C + "  ║" + R + "  Total revenue   " + G + "$%-15s" + R + C + "║" + R + "%n", rev.toPlainString());
        } catch (SQLException e) {
            System.out.println(C + "  ║" + R + "  " + Ansi.YELLOW + "(could not load stats)" + R + "           " + C + "║" + R);
        }

        System.out.println(C + "  ╚══════════════════════════════════╝" + R);
        System.out.println();
    }
}
