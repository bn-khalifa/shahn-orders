package com.shahn.orders;

/**
 * A product from products.csv. Owner: M1 (SHAHN-3).
 * Rules: price in long piastres above 0, stock 0 or more.
 */
public record Product(String sku, String name, Category category, long pricePiastres, int stock) {

    public Product {
        // TODO SHAHN-3: validate, throw IllegalArgumentException with a clear message
    }
}
