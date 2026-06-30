package com.smartstore.ui;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class CsvExporter {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private CsvExporter() {}

    public static void export(String reportName, List<String> rows) {
        String filename = reportName.toLowerCase().replace(' ', '_') + "_" + LocalDateTime.now().format(FMT) + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            rows.forEach(pw::println);
            System.out.println(Ansi.GREEN + "Exported " + rows.size() + " rows → " + filename + Ansi.RESET);
        } catch (IOException e) {
            System.out.println(Ansi.RED + "Export failed: " + e.getMessage() + Ansi.RESET);
        }
    }
}
