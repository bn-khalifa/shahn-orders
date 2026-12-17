package com.shahn.orders;

import java.util.List;

/**
 * Orders kept and problems ("line N: reason") from one import, both in file order. Owner: M5 (SHAHN-23).
 * The products and the Inventory are not in here: Main builds them and passes them into
 * OrderImporter.importDay, so it keeps them for the day report and the stock check.
 */
public record ImportResult(List<Order> orders, List<String> problems) {
}
