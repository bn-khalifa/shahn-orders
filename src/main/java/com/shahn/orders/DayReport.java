package com.shahn.orders;

import java.util.List;

// TODO M6 (note from M1): from(...) needs the Repository<String, Product> to find each order's category
//  (an Order holds only the sku). ImportResult doesn't return it yet: see the note on ImportResult and agree with M5.
//  Customers are the same when the phone matches (Customer.equals/hashCode use the phone only), so a HashMap/HashSet
//  keyed by Customer counts each customer once for the top 3 and the 9 distinct customers.
/** The day report. Owner: M6 (SHAHN-27, SHAHN-28). */
public class DayReport {

    public static DayReport from(List<Order> orders, Repository<String, Product> products) {
        // TODO SHAHN-27
        throw new UnsupportedOperationException("TODO SHAHN-27");
    }
}
