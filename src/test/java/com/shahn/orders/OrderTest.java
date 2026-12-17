package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: M1 (SHAHN-6).
 */
class OrderTest {

    // Customers (taken from data/orders_import.csv)
    private Customer aya;              // 01012345678, "Aya Hassan"
    private Customer karim;            // 01098765432, "Karim Mostafa" (line 20, SO-1017)

    // Valid orders: every order starts NEW on import (brief rules)
    private Order ayaOrder;            // line 2, SO-1001: 2 x SH-101 at 25000 = 50000
    private Order singleUnitOrder;     // line 3, SO-1002: 1 x SH-201 at 55000 = 55000 (quantity boundary: 1)

    // Invalid values: an Order can't be built with these, the constructor throws
    private int zeroQuantity;          // line 20, SO-1017: the brief's "Quantity must be positive: 0"
    private int negativeQuantity;
    private long zeroTotal;
    private long negativeTotal;
    private String blankId;
    private String blankSku;

    @BeforeEach
    void setUp() {
        aya = new Customer("01012345678", "Aya Hassan");
        karim = new Customer("01098765432", "Karim Mostafa");

        ayaOrder = new Order("SO-1001", aya, "SH-101", 2, OrderStatus.NEW, 50000L);
        singleUnitOrder = new Order("SO-1002", new Customer("01198765432", "Omar Khaled"), "SH-201", 1, OrderStatus.NEW, 55000L);

        zeroQuantity = 0;
        negativeQuantity = -1;
        zeroTotal = 0;
        negativeTotal = -5;
        blankId = "   ";
        blankSku = "   ";
    }

    @Test
    void validOrderKeepsItsValues() {
        assertEquals("SO-1001", ayaOrder.id());
        assertEquals(aya, ayaOrder.customer());
        assertEquals("SH-101", ayaOrder.sku());
        assertEquals(2, ayaOrder.quantity());
        assertEquals(OrderStatus.NEW, ayaOrder.status());
        assertEquals(50000L, ayaOrder.totalPiastres());
    }

    @Test
    void quantityOfOneIsAccepted() {
        assertEquals(1, singleUnitOrder.quantity());
        assertEquals(55000L, singleUnitOrder.totalPiastres());
    }

    @Test
    void line20ZeroQuantityIsRejectedBeforeTheTotal() {
        // The real SO-1017: quantity 0, so its total is 0 x 15000 = 0 as well.
        // The quantity check must run first, so the problem list shows the quantity message.
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1017", karim, "SH-103", zeroQuantity, OrderStatus.NEW, zeroTotal));
        assertEquals("Quantity must be positive: 0", e.getMessage());
    }

    @Test
    void negativeQuantityIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1017", karim, "SH-103", negativeQuantity, OrderStatus.NEW, 15000L));
        assertEquals("Quantity must be positive: -1", e.getMessage());
    }

    @Test
    void zeroTotalIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1017", karim, "SH-103", 2, OrderStatus.NEW, zeroTotal));
        assertEquals("Total must be positive: 0", e.getMessage());
    }

    @Test
    void negativeTotalIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1017", karim, "SH-103", 2, OrderStatus.NEW, negativeTotal));
        assertEquals("Total must be positive: -5", e.getMessage());
    }

    @Test
    void blankIdIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order(blankId, karim, "SH-103", 2, OrderStatus.NEW, 30000L));
        assertEquals("ID is required", e.getMessage());
    }

    @Test
    void blankSkuIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1017", karim, blankSku, 2, OrderStatus.NEW, 30000L));
        assertEquals("SKU is required", e.getMessage());
    }

    @Test
    void nullCustomerIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1017", null, "SH-103", 2, OrderStatus.NEW, 30000L));
        assertEquals("Customer is required", e.getMessage());
    }

    @Test
    void nullStatusIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Order("SO-1017", karim, "SH-103", 2, null, 30000L));
        assertEquals("Status is required", e.getMessage());
    }

    @Test
    void movingDeliveredOrderShouldThrowInvalidTransitionException() {
        Order order = new Order(
                "SO-1001",
                aya,
                "SH-101",
                1,
                OrderStatus.DELIVERED,
                1000L
        );

        InvalidTransitionException exception = assertThrows(
                InvalidTransitionException.class,
                () -> order.moveTo(OrderStatus.PAID)
        );

        assertEquals(
                "Cannot move SO-1001 from DELIVERED to PAID",
                exception.getMessage()
        );
    }
}
