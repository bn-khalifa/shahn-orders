package com.shahn.orders;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class OrderStatusTest {



    @ParameterizedTest
    @CsvSource({
            "NEW, PAID",
            "NEW, CANCELLED",
            "PAID, SHIPPED",
            "PAID, CANCELLED",
            "SHIPPED, DELIVERED"
    })
    void legalMovesShouldPass(OrderStatus from, OrderStatus to) {
        assertTrue(from.canMoveTo(to));
    }

    @ParameterizedTest
    @CsvSource({
            "NEW, SHIPPED",
            "NEW, NEW",
            "NEW, DELIVERED",
            "PAID, NEW",
            "PAID, PAID",
            "PAID, DELIVERED",
            "SHIPPED, NEW",
            "SHIPPED, PAID",
            "SHIPPED, CANCELLED",
            "SHIPPED, SHIPPED",
            "DELIVERED, NEW",
            "DELIVERED, PAID",
            "DELIVERED, SHIPPED",
            "DELIVERED, DELIVERED",
            "DELIVERED, CANCELLED",
            "CANCELLED, NEW",
            "CANCELLED, PAID",
            "CANCELLED, SHIPPED",
            "CANCELLED, DELIVERED",
            "CANCELLED, CANCELLED"
    })
    void illegalMovesShouldFail(OrderStatus from, OrderStatus to) {
        assertFalse(from.canMoveTo(to));
    }
}
