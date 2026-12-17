package com.shahn.orders;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Stock on the shelf, per sku. Owner: M3 (SHAHN-15). */
public class Inventory {
    private final Map<String, Integer> storage = new LinkedHashMap<>();

    public Inventory(List<Product> products){
        for(Product product : products){
            storage.put(product.sku(), product.stock());
        }
    }

    public int stockOf(String sku){
        Objects.requireNonNull(sku, "SKU must not be null");

        return Optional.ofNullable(storage.get(sku))
                .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + sku));
    }

    public void take(String sku, int qty) throws OutOfStockException {
        if(qty <= 0) throw new IllegalArgumentException("Quantity must be positive: " + qty);

        int left = stockOf(sku);

        if(qty > left) throw new OutOfStockException(sku, qty, left);

        storage.put(sku, (left - qty));
    }

    /**
     * Puts qty units back on the shelf, e.g. when a PAID order is cancelled (stretch goal).
     * The opposite of take: rejects a quantity of 0 or less and an unknown sku.
     */
    public void giveBack(String sku, int qty) {
        if(qty <= 0) throw new IllegalArgumentException("Quantity must be positive: " + qty);

        int left = stockOf(sku);

        storage.put(sku, (left + qty));
    }
}
