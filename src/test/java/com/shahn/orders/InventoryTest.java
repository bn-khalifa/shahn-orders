package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: M3 (SHAHN-17).
 * Covers the stock boundary from the brief: take all the units left, then one more.
 */
class InventoryTest {

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        // Fresh shelf for every test, with the real start-of-day stock from data/products.csv
        inventory = new Inventory(List.of(
                new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000L, 4),
                new Product("SH-101", "Silicone Case iPhone 15", Category.CASES, 25000L, 20)
        ));
    }

    @Test
    void newInventory_hasStartingStock() {
        assertEquals(4, inventory.stockOf("SH-202"));
        assertEquals(20, inventory.stockOf("SH-101"));
    }

    @Test
    void takeSome_reducesStock() throws OutOfStockException {
        inventory.take("SH-202", 3);

        assertEquals(1, inventory.stockOf("SH-202"));
    }

    @Test
    void takeSome_leavesOtherProductsUnchanged() throws OutOfStockException {
        inventory.take("SH-202", 3);

        assertEquals(20, inventory.stockOf("SH-101"));
    }

    @Test
    void takeAllLeft_leavesZero() throws OutOfStockException {
        // Boundary: taking exactly the units left is allowed
        inventory.take("SH-202", 4);

        assertEquals(0, inventory.stockOf("SH-202"));
    }

    @Test
    void takeOneMoreAfterEmpty_throws() throws OutOfStockException {
        // Boundary: shelf is empty, one more unit must be refused
        inventory.take("SH-202", 4);

        var e = assertThrows(OutOfStockException.class, () -> inventory.take("SH-202", 1));

        assertEquals("Out of stock: SH-202 wants 1, 0 left", e.getMessage());
        assertEquals(0, inventory.stockOf("SH-202"));
    }

    @Test
    void takeMoreThanLeft_throwsWithBriefMessage() throws OutOfStockException {
        // The brief's own example: 1 left, an order wants 2
        inventory.take("SH-202", 3);

        var e = assertThrows(OutOfStockException.class, () -> inventory.take("SH-202", 2));

        assertEquals("Out of stock: SH-202 wants 2, 1 left", e.getMessage());
    }

    @Test
    void failedTake_keepsStockUnchanged() throws OutOfStockException {
        inventory.take("SH-202", 3);

        assertThrows(OutOfStockException.class, () -> inventory.take("SH-202", 2));

        assertEquals(1, inventory.stockOf("SH-202"));
    }

    @Test
    void takeZero_throws() {
        var e = assertThrows(IllegalArgumentException.class, () -> inventory.take("SH-202", 0));

        assertEquals("Quantity must be positive: 0", e.getMessage());
    }

    @Test
    void takeNegative_throwsAndDoesNotAddStock() {
        var e = assertThrows(IllegalArgumentException.class, () -> inventory.take("SH-202", -5));

        assertEquals("Quantity must be positive: -5", e.getMessage());
        assertEquals(4, inventory.stockOf("SH-202"));
    }

    @Test
    void stockOfUnknownSku_throws() {
        var e = assertThrows(IllegalArgumentException.class, () -> inventory.stockOf("SH-999"));

        assertEquals("Unknown product: SH-999", e.getMessage());
    }

    @Test
    void takeUnknownSku_throws() {
        var e = assertThrows(IllegalArgumentException.class, () -> inventory.take("SH-999", 1));

        assertEquals("Unknown product: SH-999", e.getMessage());
    }

    // ---- Stretch: giveBack (M3(6)) ----

    @Test
    void takeThenGiveBack_restoresTheStock() throws OutOfStockException {
        inventory.take("SH-202", 3);

        inventory.giveBack("SH-202", 3);

        assertEquals(4, inventory.stockOf("SH-202"));
    }

    @Test
    void giveBack_afterEmptyShelf_makesUnitsAvailableAgain() throws OutOfStockException {
        inventory.take("SH-202", 4);
        inventory.giveBack("SH-202", 2);

        inventory.take("SH-202", 2); // would throw if the units were not back

        assertEquals(0, inventory.stockOf("SH-202"));
    }

    @Test
    void giveBack_leavesOtherProductsUnchanged() {
        inventory.giveBack("SH-202", 1);

        assertEquals(20, inventory.stockOf("SH-101"));
    }

    @Test
    void giveBackZero_throwsAndKeepsStock() {
        var e = assertThrows(IllegalArgumentException.class, () -> inventory.giveBack("SH-202", 0));

        assertEquals("Quantity must be positive: 0", e.getMessage());
        assertEquals(4, inventory.stockOf("SH-202"));
    }

    @Test
    void giveBackNegative_throwsAndDoesNotRemoveStock() {
        var e = assertThrows(IllegalArgumentException.class, () -> inventory.giveBack("SH-202", -3));

        assertEquals("Quantity must be positive: -3", e.getMessage());
        assertEquals(4, inventory.stockOf("SH-202"));
    }

    @Test
    void giveBackUnknownSku_throws() {
        var e = assertThrows(IllegalArgumentException.class, () -> inventory.giveBack("SH-999", 1));

        assertEquals("Unknown product: SH-999", e.getMessage());
    }
}
