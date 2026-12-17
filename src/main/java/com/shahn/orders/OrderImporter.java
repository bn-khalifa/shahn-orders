package com.shahn.orders;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Imports the day's orders. Owner: M5 (SHAHN-22, SHAHN-23).
 * <p>
 * Main builds the products (ProductLoader) and the Inventory and passes them in, so it still has them
 * after the import: the products for the day report, the Inventory for the end-of-day stock check.
 * <p>
 * A bad line never stops the import: its reason is kept as "line N: reason" (line 1 is the header)
 * and the import goes on with the next line. Blank lines are skipped without a problem.
 */
public class OrderImporter {

    private final OrderLineParser parser = new OrderLineParser();

    public ImportResult importDay(Repository<String, Product> products, Inventory inventory, Path orders)
            throws IOException {
        List<Order> imported = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        Set<String> importedIds = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(orders)) {
            reader.readLine(); // line 1: the header
            int lineNumber = 1;

            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                // try/catch INSIDE the loop: one bad line is recorded, the next line still runs
                try {
                    Order order = importLine(line, products, inventory, importedIds);
                    imported.add(order);
                    importedIds.add(order.id()); // remembered only after a successful import
                } catch (IllegalArgumentException | OutOfStockException | InvalidTransitionException e) {
                    problems.add("line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return new ImportResult(List.copyOf(imported), List.copyOf(problems));
    }

    /** Turns one line into an imported order, or throws with the reason the line is skipped. */
    private Order importLine(String line, Repository<String, Product> products, Inventory inventory,
                             Set<String> importedIds) throws OutOfStockException, InvalidTransitionException {
        ParsedLine parsed = parser.parse(line); // 6 fields, whole-number quantity, known status

        if (importedIds.contains(parsed.orderId())) {
            throw new IllegalArgumentException("Duplicate order id: " + parsed.orderId());
        }

        Customer customer = new Customer(parsed.customerPhone(), parsed.customerName()); // 11-digit phone

        Product product = products.findById(parsed.sku())
                .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + parsed.sku()));

        long total = product.pricePiastres() * parsed.quantity();
        Order order = new Order(parsed.orderId(), customer, parsed.sku(), parsed.quantity(),
                OrderStatus.NEW, total); // quantity above 0

        for (OrderStatus next : stepsTo(parsed.status())) {
            order = order.moveTo(next);
        }

        // Stock is taken last, so a line skipped for any other reason never touches the shelf
        if (order.status() != OrderStatus.CANCELLED) {
            inventory.take(order.sku(), order.quantity());
        }
        return order;
    }

    /** The moves from NEW to the status in the file, one step at a time. */
    private static List<OrderStatus> stepsTo(OrderStatus target) {
        return switch (target) {
            case NEW -> List.of();
            case PAID -> List.of(OrderStatus.PAID);
            case SHIPPED -> List.of(OrderStatus.PAID, OrderStatus.SHIPPED);
            case DELIVERED -> List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.DELIVERED);
            case CANCELLED -> List.of(OrderStatus.CANCELLED);
        };
    }
}
