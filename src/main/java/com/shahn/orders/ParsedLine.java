package com.shahn.orders;

public record ParsedLine(
        String orderId,
        String customerPhone,
        String customerName,
        String sku,
        int quantity,
        OrderStatus status
) {
}
