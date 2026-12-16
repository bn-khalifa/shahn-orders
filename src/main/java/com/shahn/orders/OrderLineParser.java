package com.shahn.orders;

import java.util.Locale;

public class OrderLineParser {

    public ParsedLine parse(String line) {
        String[] fields = line.split(",", -1);

        if (fields.length != 6) {
            throw new IllegalArgumentException(
                    "Expected 6 fields but got " + fields.length);
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        int quantity;
        try {
            quantity = Integer.parseInt(fields[4]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Quantity is not a number: " + fields[4]);
        }
        String statusText = fields[5].toUpperCase(Locale.ROOT);
        OrderStatus status;
        try {
            status = OrderStatus.valueOf(statusText);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown status: " + statusText);
        }
        return new ParsedLine(
                fields[0],
                fields[1],
                fields[2],
                fields[3],
                quantity,
                status);
    }
}
