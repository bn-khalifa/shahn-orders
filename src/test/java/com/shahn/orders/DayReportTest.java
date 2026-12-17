package com.shahn.orders;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DayReportTest {

    @Test
    void from_smallTestFile_computesTotalsAndTopCustomers() throws IOException {
        Repository<String, Product> products = new Repository<>();
        products.save("SKU-CASE", new Product("SKU-CASE", "Clear Case", Category.CASES, 25000L, 20));
        products.save("SKU-CHG", new Product("SKU-CHG", "Fast Charger", Category.CHARGERS, 50000L, 15));
        products.save("SKU-AUD", new Product("SKU-AUD", "Earbuds", Category.AUDIO, 75000L, 10));

        List<Order> orders = loadOrders("/small-orders-test.csv");
        DayReport report = DayReport.from(orders, products);

        assertEquals(3, report.totalOrders());
        assertEquals(123450L + 50000L + 75000L, report.totalRevenue());
        assertEquals(3, report.distinctCustomers());

        assertEquals(123450L, report.revenueByCategory().get(Category.CASES));
        assertEquals(50000L, report.revenueByCategory().get(Category.CHARGERS));
        assertEquals(75000L, report.revenueByCategory().get(Category.AUDIO));

        assertEquals(3, report.topCustomers().size());
        assertEquals("01000000001", report.topCustomers().get(0).phone());

        assertNotNull(report.openOrders());
        assertTrue(report.openOrders().size() >= 0);
    }

    private List<Order> loadOrders(String resourcePath) throws IOException {
        InputStream in = getClass().getResourceAsStream(resourcePath);
        assertNotNull(in, "Missing test file in src/test/resources: " + resourcePath);

        List<Order> orders = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            int index = 1;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                // الصيغة: orderId,sku,phone,customerName,quantity,totalPiastres
                String[] parts = trimmed.split(",");
                String id = parts[0].trim();
                String sku = parts[1].trim();
                String phone = parts[2].trim();
                String name = parts[3].trim();
                int qty = Integer.parseInt(parts[4].trim());
                long total = Long.parseLong(parts[5].trim());

                Customer customer = new Customer(phone, name);
                // استخدم أول قيمة متاحة في OrderStatus عندك، أو مرّرها حسب تعريف OrderStatus
                OrderStatus status = OrderStatus.values()[0];
                orders.add(new Order(id.isEmpty() ? "ORD-" + index : id, customer, sku, qty, status, total));
                index++;
            }
        }
        return orders;
    }
}

