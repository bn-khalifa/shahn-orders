package com.shahn.orders;

/**
 * A customer, identified by phone only. Owner: M1 (SHAHN-4).
 * Rule: phone is 11 digits -> otherwise "Phone must be 11 digits: <phone>".
 * Rule: equals() and hashCode() use the phone only, never the name.
 */
public record Customer(String phone, String name) {

    public Customer {
        // TODO SHAHN-4: validate phone (11 digits), throw IllegalArgumentException
    }

    // TODO SHAHN-4: override equals() and hashCode() from phone only
}
