package com.shahn.orders;

import java.util.List;

/** Orders kept and problems ("line N: <reason>") from one import. Owner: M5 (SHAHN-23). */
public record ImportResult(List<Order> orders, List<String> problems) {
}
