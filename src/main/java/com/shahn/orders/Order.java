package com.shahn.orders;

/**
 * One order of one product. Owner: M1 (SHAHN-5), moveTo: M2 (SHAHN-10).
 * Rules: quantity above 0 -> otherwise "Quantity must be positive: <q>"; total in long piastres.
 */
public record Order(String id, Customer customer, String sku, int quantity, OrderStatus status, long totalPiastres) {

    public Order {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
        if (totalPiastres <= 0) {
            throw new IllegalArgumentException("Total must be positive: " + totalPiastres);
        }
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID is required");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer is required");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
    }


    public Order moveTo(OrderStatus next) throws InvalidTransitionException {
        if (!status.canMoveTo(next)) {
            throw new InvalidTransitionException(
                    "Cannot move " + id + " from " + status + " to " + next
            );
        }

        return new Order(
                id,
                customer,
                sku,
                quantity,
                next,
                totalPiastres
        );
    }
}
