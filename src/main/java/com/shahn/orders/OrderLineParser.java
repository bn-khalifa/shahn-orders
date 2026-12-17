package com.shahn.orders;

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
        OrderStatus status = OrderStatus.parse(fields[5]);
        return new ParsedLine(
                fields[0],
                fields[1],
                fields[2],
                fields[3],
                quantity,
                status);
    }
}
