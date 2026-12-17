package com.shahn.orders;

import java.util.ArrayDeque;
import java.util.Collections;



// TODO M6 (note from M1): from(...) needs the Repository<String, Product> to find each order's category
//  (an Order holds only the sku). ImportResult doesn't return it yet: see the note on ImportResult and agree with M5.
//  Customers are the same when the phone matches (Customer.equals/hashCode use the phone only), so a HashMap/HashSet
//  keyed by Customer counts each customer once for the top 3 and the 9 distinct customers.
/** The day report. Owner: M6 (SHAHN-27, SHAHN-28). */
public class DayReport {

    private final int totalOrders;
    private final int distinctCustomers;
    private final long totalRevenue;
    private final EnumMap<Category, Long> revenueByCategory;
    private final List<Customer> topCustomers;
    private final Queue<Order> openOrders;

    public DayReport(
            int totalOrders,
            int distinctCustomers,
            long totalRevenue,
            Map<Category, Long> revenueByCategory,
            List<Customer> topCustomers,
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
        this.openOrders = openOrders == null ? new ArrayDeque<>() : new ArrayDeque<>(openOrders);
    }

    public static DayReport from(List<Order> orders, Repository<String, Product> products) {
        // TODO SHAHN-27
        Objects.requireNonNull(orders, "orders must not be null");
        Objects.requireNonNull(products, "products must not be null");

        Set<Customer> uniqueCustomers = new HashSet<>();
        Map<Customer, Long> spendByCustomer = new HashMap<>();
        EnumMap<Category, Long> revenueByCategory = new EnumMap<>(Category.class);
        Queue<Order> openOrders = new ArrayDeque<>();

        long totalRevenue = 0L;
        int processedOrders = 0;

        for (Order order : orders) {
            if (order == null) {
                continue;
            }
            processedOrders++;

            String sku = order.sku();
            Customer customer = order.customer();
            long amount = order.totalPiastres();

            totalRevenue += amount;

            if (customer != null) {
                uniqueCustomers.add(customer);
                spendByCustomer.merge(customer, amount, Long::sum);
            }

            if (sku != null && !sku.isBlank()) {
                Product product = products.findById(sku).orElse(null);
                if (product != null && product.category() != null) {
                    revenueByCategory.merge(product.category(), amount, Long::sum);
                }
            }

            if (isOpenOrder(order)) {
                openOrders.add(order);
            }
        }

        // سلسلة Comparator لأعلى 3 عملاء: الأعلى إنفاقًا أولًا ثم رقم الهاتف تصاعديًا عند التعادل
        Comparator> topCustomerComparator =
                Map.Entry.<Customer, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(
                                entry -> entry.getKey().phone(),
                                Comparator.nullsLast(Comparator.naturalOrder())
                        );

        List<Customer> top3 = spendByCustomer.entrySet().stream()
                .sorted(topCustomerComparator)
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        return new DayReport(
                processedOrders,
                uniqueCustomers.size(),
                totalRevenue,
                revenueByCategory,
                top3,
                openOrders
        );
    }

    private static boolean isOpenOrder(Order order) {
        if (order.status() == null) {
            return false;
        }
        String statusName = order.status().name();
        // عدّل الحالات المغلقة/المنتهية حسب قيم OrderStatus عندك إذا لزم الأمر
        return !"DELIVERED".equals(statusName)
                && !"CANCELLED".equals(statusName)
                && !"CLOSED".equals(statusName);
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

    public Queue<Order> openOrders() {
        return new ArrayDeque<>(openOrders);
    }
}
