package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: M5 (SHAHN-24).
 * orders-small.csv (all NEW, so no status moves are needed):
 * line 2 good (SO-1 takes 3 of SH-202), line 3 blank, line 4 unknown product, line 5 duplicate SO-1,
 * line 6 messy and out of stock (wants 2, 1 left), line 7 good (takes the last SH-202),
 * line 8 bad phone, line 9 SO-3 again: allowed, because SO-3 failed on line 6.
 */
class OrderImporterTest {

    private static final Path SMALL_ORDERS = Path.of("src/test/resources/orders-small.csv");

    private Repository<String, Product> products;
    private Inventory inventory;
    private OrderImporter importer;

    @BeforeEach
    void setUp() {
        products = new Repository<>();
        products.save("SH-202", new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000L, 4));
        products.save("SH-101", new Product("SH-101", "Silicone Case iPhone 15", Category.CASES, 25000L, 20));
        inventory = new Inventory(products.findAll());
        importer = new OrderImporter();
    }

    @Test
    void importDay_keepsGoodOrdersInFileOrder() throws IOException {
        ImportResult result = importer.importDay(products, inventory, SMALL_ORDERS);

        List<String> ids = result.orders().stream().map(Order::id).toList();
        assertEquals(List.of("SO-1", "SO-4", "SO-3"), ids);
    }

    @Test
    void importDay_recordsEveryBadLineWithItsReasonAndGoesOn() throws IOException {
        ImportResult result = importer.importDay(products, inventory, SMALL_ORDERS);

        assertEquals(List.of(
                "line 4: Unknown product: SH-999",
                "line 5: Duplicate order id: SO-1",
                "line 6: Out of stock: SH-202 wants 2, 1 left",
                "line 8: Phone must be 11 digits: 0101234567"
        ), result.problems());
    }

    @Test
    void importDay_duplicateIdIsImportedOnce() throws IOException {
        ImportResult result = importer.importDay(products, inventory, SMALL_ORDERS);

        long timesSo1 = result.orders().stream().filter(o -> o.id().equals("SO-1")).count();
        assertEquals(1, timesSo1);
    }

    @Test
    void importDay_failedIdCanBeImportedLater() throws IOException {
        ImportResult result = importer.importDay(products, inventory, SMALL_ORDERS);

        Order so3 = result.orders().stream().filter(o -> o.id().equals("SO-3")).findFirst().orElseThrow();
        assertEquals("SH-101", so3.sku()); // the line 9 version, not the out-of-stock line 6
    }

    @Test
    void importDay_takesStockInFileOrderAndSkippedLinesTakeNone() throws IOException {
        importer.importDay(products, inventory, SMALL_ORDERS);

        assertEquals(0, inventory.stockOf("SH-202"));  // 3 (SO-1) + 1 (SO-4); the failed 2 took nothing
        assertEquals(19, inventory.stockOf("SH-101")); // 1 (SO-3 on line 9); the bad-phone line took nothing
    }

    @Test
    void importDay_computesTotalInPiastresAndStartsNew() throws IOException {
        ImportResult result = importer.importDay(products, inventory, SMALL_ORDERS);

        Order so1 = result.orders().get(0);
        assertEquals(360000L, so1.totalPiastres()); // 3 x 120000
        assertEquals(OrderStatus.NEW, so1.status());
    }

    @Test
    void importDay_trimsMessyValuesAndCustomerIsSameByPhone() throws IOException {
        ImportResult result = importer.importDay(products, inventory, SMALL_ORDERS);

        Order so4 = result.orders().get(1);
        Order so3 = result.orders().get(2);
        assertEquals("01198765432", so4.customer().phone());
        assertEquals(so4.customer(), so3.customer());
    }

    @Test
    void importDay_missingFile_throws() {
        assertThrows(NoSuchFileException.class,
                () -> importer.importDay(products, inventory, Path.of("no-such-orders.csv")));
    }
}
