package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: M1 (SHAHN-6).
 */
class ProductTest {

    // Valid products (taken from data/products.csv)
    private Product charger;           // SH-202, 65W GaN Charger, CHARGERS, 120000, stock 4

    // Boundary products: the smallest values the rules allow
    private Product emptyShelfProduct; // SH-202 with stock 0, as it ends the day (brief self-check)
    private Product onePiastreProduct; // price 1, the lowest price above 0

    // Invalid values: a Product can't be built with these, the constructor throws
    private long zeroPrice;
    private long negativePrice;
    private int negativeStock;
    private String blankSku;
    private String blankName;

    @BeforeEach
    void setUp() {
        charger = new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000L, 4);

        emptyShelfProduct = new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000L, 0);
        onePiastreProduct = new Product("SH-000", "Test Sticker", Category.CASES, 1L, 1);

        zeroPrice = 0L;
        negativePrice = -1L;
        negativeStock = -1;
        blankSku = "   ";
        blankName = "   ";
    }

    @Test
    void negativePriceIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Product("SH-202", "Test Product", Category.CHARGERS, negativePrice, 10));
        assertEquals("Price cannot be 0 or negative: -1", e.getMessage());
    }

    @Test
    void zeroPriceIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Product("SH-202", "Test Product", Category.CHARGERS, zeroPrice, 10));
        assertEquals("Price cannot be 0 or negative: 0", e.getMessage());
    }

    @Test
    void negativeStockIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Product("SH-202", "Test Product", Category.CHARGERS, 10000L, negativeStock));
        assertEquals("Stock must be 0 or more: -1", e.getMessage());
    }

    @Test
    void blankSkuIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Product(blankSku, "Test Product", Category.CASES, 10000L, 1));
        assertEquals("SKU is required", e.getMessage());
    }

    @Test
    void blankNameIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Product("SH-202", blankName, Category.CHARGERS, 10000L, 1));
        assertEquals("Name is required", e.getMessage());
    }

    @Test
    void validProductKeepsItsValues() {
        assertEquals("SH-202", charger.sku());
        assertEquals("65W GaN Charger", charger.name());
        assertEquals(Category.CHARGERS, charger.category());
        assertEquals(120000L, charger.pricePiastres());
        assertEquals(4, charger.stock());
    }

    @Test
    void stockOfZeroIsAccepted() {
        // SH-202 ends the day with 0 left (brief self-check), so 0 must be a valid stock
        assertEquals(0, emptyShelfProduct.stock());
    }

    @Test
    void priceOfOnePiastreIsAccepted() {
        assertEquals(1L, onePiastreProduct.pricePiastres());
    }
}
