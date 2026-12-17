package com.shahn.orders;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: M3 (SHAHN-16).
 * products-small.csv has a header, one clean line, one blank line and one messy line
 * (spaces around every value, category in small letters).
 */
class ProductLoaderTest {

    private static final Path SMALL_FILE = Path.of("src/test/resources/products-small.csv");
    private static final Path BAD_LINE_FILE = Path.of("src/test/resources/products-bad-line.csv");
    private static final Path REAL_FILE = Path.of("data/products.csv");

    @Test
    void load_skipsHeaderAndBlankLines() throws IOException {
        Repository<String, Product> products = ProductLoader.load(SMALL_FILE);

        assertEquals(2, products.findAll().size());
    }

    @Test
    void load_cleanLine_isParsed() throws IOException {
        Repository<String, Product> products = ProductLoader.load(SMALL_FILE);

        assertEquals(
                new Product("SH-101", "Silicone Case iPhone 15", Category.CASES, 25000L, 20),
                products.findById("SH-101").orElseThrow());
    }

    @Test
    void load_messyLine_isTrimmedAndParsed() throws IOException {
        Repository<String, Product> products = ProductLoader.load(SMALL_FILE);

        assertEquals(
                new Product("SH-202", "65W GaN Charger", Category.CHARGERS, 120000L, 4),
                products.findById("SH-202").orElseThrow());
    }

    @Test
    void load_keepsFileOrder() throws IOException {
        Repository<String, Product> products = ProductLoader.load(SMALL_FILE);

        assertEquals("SH-101", products.findAll().get(0).sku());
        assertEquals("SH-202", products.findAll().get(1).sku());
    }

    @Test
    void load_realFile_hasTenProductsWithStartOfDayStock() throws IOException {
        Repository<String, Product> products = ProductLoader.load(REAL_FILE);

        assertEquals(10, products.findAll().size());
        assertEquals(4, products.findById("SH-202").orElseThrow().stock());
        assertEquals(5, products.findById("SH-301").orElseThrow().stock());
        assertEquals(20, products.findById("SH-101").orElseThrow().stock());
    }

    @Test
    void load_lineWithMissingField_throwsWithClearMessage() {
        var e = assertThrows(IllegalArgumentException.class, () -> ProductLoader.load(BAD_LINE_FILE));

        assertEquals("Expected 5 fields but got 4: SH-101,Silicone Case iPhone 15,CASES,25000", e.getMessage());
    }

    @Test
    void load_missingFile_throwsNoSuchFile() {
        assertThrows(NoSuchFileException.class, () -> ProductLoader.load(Path.of("no-such-file.csv")));
    }
}
