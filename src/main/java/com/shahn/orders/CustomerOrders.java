package com.shahn.orders;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class CustomerOrders {

    public static TreeMap<String, List<Order>> groupByPhone(List<Order> orders) {
        TreeMap<String, List<Order>> grouped = new TreeMap<>();

        for (Order order : orders) {
            String phone = order.customer().phone();
            grouped.computeIfAbsent(phone, key -> new ArrayList<>()).add(order);
        }

        return grouped;
    }

    public static void print(List<Order> orders) {
        for (var entry : groupByPhone(orders).entrySet()) {
            System.out.println(entry.getKey());

            for (Order order : entry.getValue()) {
                System.out.println("  " + order.id());
            }
        }
    }
}