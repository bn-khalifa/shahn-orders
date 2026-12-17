package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The brief's self-checks on the real files. Owner: M5 (import) + M3 (end-of-day stock, SHAHN-18).
 * Every non-NEW line walks through Order.moveTo, so this needs M2's moveTo (SHAHN-10):
 * remove @Disabled once it is merged.
 */
@Disabled("Enable once M2's Order.moveTo (SHAHN-10) is merged")
class ImportSelfCheckTest {

    private Inventory inventory;
    private ImportResult result;

    @BeforeEach
    void importTheRealDay() throws IOException {
        Repository<String, Product> products = ProductLoader.load(Path.of("data/products.csv"));
        inventory = new Inventory(products.findAll());
        result = new OrderImporter().importDay(products, inventory, Path.of("data/orders_import.csv"));
    }

    @Test
    void imports29Orders() {
        assertEquals(29, result.orders().size());
    }

    @Test
    void skipsTenLinesWithTheBriefsReasonsInFileOrder() {
        assertEquals(List.of(
                "line 11: Quantity is not a number: two",
                "line 12: Unknown product: SH-999",
                "line 14: Duplicate order id: SO-1007",
                "line 15: Phone must be 11 digits: 0101234567",
                "line 17: Out of stock: SH-202 wants 2, 1 left",
                "line 20: Quantity must be positive: 0",
                "line 23: Expected 6 fields but got 5",
                "line 24: Unknown status: RETURNED",
                "line 29: Out of stock: SH-301 wants 3, 2 left",
                "line 33: Duplicate order id: SO-1021"
        ), result.problems());
    }

    @Test
    void endOfDayStockMatchesTheBrief() {
        assertEquals(0, inventory.stockOf("SH-202"));
        assertEquals(1, inventory.stockOf("SH-301"));
        assertEquals(14, inventory.stockOf("SH-101"));
    }
}
