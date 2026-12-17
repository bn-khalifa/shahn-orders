package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: M6 (SHAHN-29). Report numbers from a small test file in src/test/resources.
 * small-orders-test.csv: Ali (2 revenue orders, same phone, names differ), Sara (SHIPPED + a CANCELLED one),
 * Mona (NEW only), Omar (DELIVERED). Revenue: CASES 75000, CHARGERS 50000, AUDIO 75000, CABLES 0 = 200000.
 */
class DayReportTest {

    private DayReport report;

    @BeforeEach
    void setUp() throws IOException {
        Repository<String, Product> products = new Repository<>();
        products.save("SKU-CASE", new Product("SKU-CASE", "Clear Case", Category.CASES, 25000L, 20));
        products.save("SKU-CHG", new Product("SKU-CHG", "Fast Charger", Category.CHARGERS, 50000L, 15));
        products.save("SKU-AUD", new Product("SKU-AUD", "Earbuds", Category.AUDIO, 75000L, 10));

        report = DayReport.from(loadOrders("/small-orders-test.csv"), products);
    }

    @Test
    void revenueCountsOnlyPaidShippedAndDelivered() {
        assertEquals(200000L, report.totalRevenue()); // the NEW (75000) and CANCELLED (150000) orders are left out
    }

    @Test
    void revenueByCategoryListsEveryCategory() {
        assertEquals(75000L, report.revenueByCategory().get(Category.CASES));
        assertEquals(50000L, report.revenueByCategory().get(Category.CHARGERS));
        assertEquals(75000L, report.revenueByCategory().get(Category.AUDIO));
        assertEquals(0L, report.revenueByCategory().get(Category.CABLES)); // sold nothing, still listed
    }

    @Test
    void topCustomersBySpendThenPhone() {
        List<String> phones = report.topCustomers().stream().map(Customer::phone).toList();

        // Ali and Omar both spent 75000: the smaller phone comes first
        assertEquals(List.of("01000000001", "01000000004", "01000000002"), phones);
        assertEquals(75000L, report.spendOf(report.topCustomers().get(0)));
    }

    @Test
    void sameCustomerByPhoneWhateverTheName() {
        assertEquals(6, report.totalOrders());
        assertEquals(4, report.distinctCustomers()); // "Ali Hassan" and "ali hassan" are one customer
    }

    @Test
    void openOrdersAreNewPaidShippedInArrivalOrder() {
        List<String> openIds = report.openOrders().stream().map(Order::id).toList();

        assertEquals(List.of("O-1", "O-3", "O-4"), openIds);
    }

    private List<Order> loadOrders(String resourcePath) throws IOException {
        InputStream in = getClass().getResourceAsStream(resourcePath);
        assertNotNull(in, "Missing test file in src/test/resources: " + resourcePath);

        List<Order> orders = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                // orderId,sku,phone,customerName,quantity,totalPiastres,status
                String[] parts = trimmed.split(",");
                Customer customer = new Customer(parts[2].trim(), parts[3].trim());
                orders.add(new Order(parts[0].trim(), customer, parts[1].trim(),
                        Integer.parseInt(parts[4].trim()), OrderStatus.valueOf(parts[6].trim()),
                        Long.parseLong(parts[5].trim())));
            }
        }
        return orders;
    }
}
