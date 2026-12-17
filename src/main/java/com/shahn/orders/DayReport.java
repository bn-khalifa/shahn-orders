package com.shahn.orders;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

/**
 * The day report. Owner: M6 (SHAHN-27, SHAHN-28).
 * Revenue and customer spend count PAID, SHIPPED and DELIVERED orders only.
 * Open orders are NEW, PAID or SHIPPED, kept in a Queue in the order they arrived.
 * Customers are the same when the phone matches (Customer.equals/hashCode use the phone only).
 */
public class DayReport {

    private static final Set<OrderStatus> REVENUE = EnumSet.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.DELIVERED);
    private static final Set<OrderStatus> OPEN = EnumSet.of(OrderStatus.NEW, OrderStatus.PAID, OrderStatus.SHIPPED);

    private final int totalOrders;
    private final int distinctCustomers;
    private final long totalRevenue;
    private final EnumMap<Category, Long> revenueByCategory;
    private final List<Customer> topCustomers;
    private final Map<Customer, Long> spendByCustomer;
    private final Queue<Order> openOrders;

    public DayReport(
            int totalOrders,
            int distinctCustomers,
            long totalRevenue,
            Map<Category, Long> revenueByCategory,
            List<Customer> topCustomers,
            Map<Customer, Long> spendByCustomer,
            Queue<Order> openOrders
    ) {
        this.totalOrders = totalOrders;
        this.distinctCustomers = distinctCustomers;
        this.totalRevenue = totalRevenue;

        EnumMap<Category, Long> categoryCopy = new EnumMap<>(Category.class);
        if (revenueByCategory != null) {
            categoryCopy.putAll(revenueByCategory);
        }
        this.revenueByCategory = categoryCopy;

        this.topCustomers = topCustomers == null ? List.of() : List.copyOf(topCustomers);
        this.spendByCustomer = spendByCustomer == null ? Map.of() : Map.copyOf(spendByCustomer);
        this.openOrders = openOrders == null ? new ArrayDeque<>() : new ArrayDeque<>(openOrders);
    }

    public static DayReport from(List<Order> orders, Repository<String, Product> products) {
        Objects.requireNonNull(orders, "orders must not be null");
        Objects.requireNonNull(products, "products must not be null");

        Set<Customer> uniqueCustomers = new HashSet<>();
        Map<Customer, Long> spendByCustomer = new HashMap<>();
        Queue<Order> openOrders = new ArrayDeque<>();

        // Every category is listed, even one that sold nothing today
        EnumMap<Category, Long> revenueByCategory = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            revenueByCategory.put(category, 0L);
        }

        long totalRevenue = 0L;

        for (Order order : orders) {
            uniqueCustomers.add(order.customer());

            if (REVENUE.contains(order.status())) {
                long amount = order.totalPiastres();
                totalRevenue += amount;
                spendByCustomer.merge(order.customer(), amount, Long::sum);

                Product product = products.findById(order.sku())
                        .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + order.sku()));
                revenueByCategory.merge(product.category(), amount, Long::sum);
            }

            if (OPEN.contains(order.status())) {
                openOrders.add(order);
            }
        }

        // Comparator chain for the top 3: spend, largest first, then phone
        Comparator<Map.Entry<Customer, Long>> topCustomerComparator =
                Map.Entry.<Customer, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(entry -> entry.getKey().phone());

        List<Customer> top3 = spendByCustomer.entrySet().stream()
                .sorted(topCustomerComparator)
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        return new DayReport(
                orders.size(),
                uniqueCustomers.size(),
                totalRevenue,
                revenueByCategory,
                top3,
                spendByCustomer,
                openOrders
        );
    }

    public int totalOrders() {
        return totalOrders;
    }

    public int distinctCustomers() {
        return distinctCustomers;
    }

    public long totalRevenue() {
        return totalRevenue;
    }

    public Map<Category, Long> revenueByCategory() {
        return Collections.unmodifiableMap(revenueByCategory);
    }

    public List<Customer> topCustomers() {
        return topCustomers;
    }

    /** What a customer spent today (PAID, SHIPPED and DELIVERED orders), 0 if nothing. */
    public long spendOf(Customer customer) {
        return spendByCustomer.getOrDefault(customer, 0L);
    }

    public Queue<Order> openOrders() {
        return new ArrayDeque<>(openOrders);
    }
}
