package com.shahn.orders;

/**
 * A customer, identified by phone only. Owner: M1 (SHAHN-4).
 * Rule: phone is 11 digits -> otherwise "Phone must be 11 digits: <phone>".
 * Rule: equals() and hashCode() use the phone only, never the name.
 */
public record Customer(String phone, String name) {

    public Customer {
        if (phone == null) {
            throw new IllegalArgumentException("Phone is required");
        }
        if (!phone.matches("\\d{11}")) {
            throw new IllegalArgumentException("Phone must be 11 digits: " + phone);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Customer customer = (Customer) o;
        return phone.equals(customer.phone);
    }

    @Override
    public int hashCode() {
        return phone.hashCode();
    }


}
