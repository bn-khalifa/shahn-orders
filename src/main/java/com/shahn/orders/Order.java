package com.shahn.orders;

/**
 * One order of one product. Owner: M1 (SHAHN-5), moveTo: M2 (SHAHN-10).
 * Rules: quantity above 0 -> otherwise "Quantity must be positive: <q>"; total in long piastres.
 */
public record Order(String id, Customer customer, String sku, int quantity, OrderStatus status, long totalPiastres) {

    public Order {
        // TODO SHAHN-5: validate, throw IllegalArgumentException with a clear message
    }

    /** Returns a new Order in the next status, or throws "Cannot move <id> from <from> to <to>". */
    public Order moveTo(OrderStatus next) throws InvalidTransitionException {
        // TODO SHAHN-10
        throw new UnsupportedOperationException("TODO SHAHN-10");
    }
}
