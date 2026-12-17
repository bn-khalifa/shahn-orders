package com.shahn.orders;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomerOrdersTest {

    @Test
    void sortsPhonesAndKeepsEachCustomersOrdersInArrivalOrder() {
        Customer mona = new Customer("01234567890", "Mona Adel");
        Customer aya = new Customer("01012345678", "Aya Hassan");
        Customer sameMona = new Customer("01234567890", "Mona A.");

        Order first = new Order("SO-3", mona, "SH-101", 1,
                OrderStatus.NEW, 25000L);
        Order second = new Order("SO-2", aya, "SH-101", 1,
                OrderStatus.PAID, 25000L);
        Order third = new Order("SO-1", sameMona, "SH-101", 1,
                OrderStatus.CANCELLED, 25000L);

        var grouped = CustomerOrders.groupByPhone(
                List.of(first, second, third));

        assertEquals(List.of(aya.phone(), mona.phone()),
                List.copyOf(grouped.keySet()));
        assertEquals(List.of(first, third), grouped.get(mona.phone()));
        assertEquals(List.of(second), grouped.get(aya.phone()));
    }

    @Test
    void returnsEmptyMapWhenThereAreNoOrders() {
        assertTrue(CustomerOrders.groupByPhone(List.of()).isEmpty());
    }
}