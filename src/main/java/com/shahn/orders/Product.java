package com.shahn.orders;

/**
 * A product from products.csv. Owner: M1 (SHAHN-3).
 * Rules: price in long piastres above 0, stock 0 or more.
 */
public record Product(String sku, String name, Category category, long pricePiastres, int stock) {

    public Product {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category is required");
        }
        if (pricePiastres <= 0) {
            throw new IllegalArgumentException("Price cannot be 0 or negative: " + pricePiastres);
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock must be 0 or more: " + stock);
        }
    }
}
