package com.shahn.orders;

import java.util.Locale;

public enum OrderStatus {
    NEW, PAID, SHIPPED, DELIVERED, CANCELLED;

    public boolean canMoveTo(OrderStatus target) {

        return switch (this) {
            case NEW ->
                    target == PAID || target == CANCELLED;

            case PAID ->
                    target == SHIPPED || target == CANCELLED;

            case SHIPPED ->
                    target == DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };
    }

    public static OrderStatus parse(String value) {

        String normalized = value.trim().toUpperCase(Locale.ROOT);

        try {
            return OrderStatus.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown status: " + normalized
            );
        }
    }
}
