package com.shahn.orders;

/** Checked (brief): "Out of stock: SH-202 wants 2, 1 left". Owner: M3 (SHAHN-15). */
public class OutOfStockException extends Exception {
    public OutOfStockException(String sku, int wanted, int left){
        super(String.format("Out of stock: %s wants %d, %d left", sku, wanted, left));
    }
}
