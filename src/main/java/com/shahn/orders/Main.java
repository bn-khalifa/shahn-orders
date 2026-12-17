package com.shahn.orders;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws IOException {
        // Import (M5): load the products, build the stock, import the day's orders
        Repository<String, Product> products = ProductLoader.load(Path.of("data/products.csv"));
        Inventory inventory = new Inventory(products.findAll());
        ImportResult result = new OrderImporter().importDay(products, inventory, Path.of("data/orders_import.csv"));

        // Keep the imported orders in a Repository too (brief step 3: products and orders), in file order
        Repository<String, Order> orders = new Repository<>();
        for (Order order : result.orders()) {
            orders.save(order.id(), order);
        }

        // Report (M6)
        DayReport report = DayReport.from(orders.findAll(), products);
        String reportText = formatReport(report, result.problems());

        // 1) Print the report and the problem list
        System.out.println(reportText);

        // 2) Save the same text to report.txt (BufferedWriter, try-with-resources)
        writeReport(Path.of("report.txt"), reportText);
    }

    private static String formatReport(DayReport report, List<String> problems) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SHAHN STORE DAY REPORT ===").append(System.lineSeparator());
        sb.append("Total Orders: ").append(report.totalOrders()).append(System.lineSeparator());
        sb.append("Distinct Customers: ").append(report.distinctCustomers()).append(System.lineSeparator());
        sb.append("Total Revenue: ").append(Money.format(report.totalRevenue())).append(System.lineSeparator());

        sb.append(System.lineSeparator()).append("--- Revenue by Category ---").append(System.lineSeparator());
        for (Map.Entry<Category, Long> entry : report.revenueByCategory().entrySet()) {
            sb.append("- ")
                    .append(entry.getKey())
                    .append(": ")
                    .append(Money.format(entry.getValue()))
                    .append(System.lineSeparator());
        }

        sb.append(System.lineSeparator()).append("--- Top 3 Customers ---").append(System.lineSeparator());
        List<Customer> topCustomers = report.topCustomers();
        for (int i = 0; i < topCustomers.size(); i++) {
            Customer customer = topCustomers.get(i);
            sb.append(i + 1).append(". ").append(customer.name())
                    .append(" (").append(customer.phone()).append(") ")
                    .append(Money.format(report.spendOf(customer)))
                    .append(System.lineSeparator());
        }

        sb.append(System.lineSeparator()).append("--- Open Orders ---").append(System.lineSeparator());
        List<Order> open = List.copyOf(report.openOrders());
        sb.append("Count: ").append(open.size()).append(System.lineSeparator());
        if (!open.isEmpty()) {
            sb.append("First: ").append(open.get(0).id())
                    .append(", last: ").append(open.get(open.size() - 1).id())
                    .append(System.lineSeparator());
        }

        sb.append(System.lineSeparator()).append("--- Problems ---").append(System.lineSeparator());
        if (problems == null || problems.isEmpty()) {
            sb.append("None").append(System.lineSeparator());
        } else {
            for (String problem : problems) {
                sb.append("* ").append(problem).append(System.lineSeparator());
            }
        }

        return sb.toString();
    }

    private static void writeReport(Path path, String content) {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(content);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write report to " + path, e);
        }
    }
}
