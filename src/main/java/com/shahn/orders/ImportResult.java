package com.shahn.orders;

import java.util.List;

// TODO M5 + M6 (note from M1): gap in the hub contract, agree on it together
//  importDay(products, orders) loads the products and takes the stock, but ImportResult only returns orders and problems.
//  Main still needs the Repository<String, Product> for DayReport.from(...) (an Order holds only the sku, not the category),
//  and the Inventory for the stock self-check (SH-202 0, SH-301 1, SH-101 14).
//  Decide how Main gets them, e.g. add them to ImportResult, or have Main build them and pass them into the importer.
/** Orders kept and problems ("line N: <reason>") from one import. Owner: M5 (SHAHN-23). */
public record ImportResult(List<Order> orders, List<String> problems) {
}
